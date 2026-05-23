import { Logger, UsePipes, ValidationPipe } from '@nestjs/common';
import {
  ConnectedSocket,
  MessageBody,
  OnGatewayConnection,
  OnGatewayDisconnect,
  OnGatewayInit,
  SubscribeMessage,
  WebSocketGateway,
  WebSocketServer,
} from '@nestjs/websockets';
import { Server, Socket } from 'socket.io';
import { FirebaseService } from '../auth/firebase.service';
import { PrismaService } from '../common/prisma.service';
import { NotificationsService } from '../notifications/notifications.service';
import { ChatService } from './chat.service';
import { SendMessageDto } from './dto/send-message.dto';

interface AuthSocket extends Socket {
  userId?: string;
  fullName?: string;
  fcmToken?: string | null;
}

@WebSocketGateway({
  cors: { origin: '*', credentials: true },
  namespace: 'chat',
})
export class ChatGateway
  implements OnGatewayInit, OnGatewayConnection, OnGatewayDisconnect
{
  @WebSocketServer() server: Server;
  private readonly logger = new Logger(ChatGateway.name);

  constructor(
    private chat: ChatService,
    private firebase: FirebaseService,
    private prisma: PrismaService,
    private notifs: NotificationsService,
  ) {}

  afterInit(server: Server) {
    server.use(async (socket: AuthSocket, next) => {
      // Dev bypass: x-test-uid header skips Firebase verification
      if (process.env.NODE_ENV === 'development') {
        const testUid = socket.handshake.headers['x-test-uid'] as string | undefined;
        if (testUid) {
          const user = await this.prisma.user.findUnique({
            where: { firebaseUid: testUid },
            select: { id: true, fullName: true, fcmToken: true },
          });
          if (user) {
            socket.userId = user.id;
            socket.fullName = user.fullName;
            socket.fcmToken = user.fcmToken;
            return next();
          }
        }
      }

      const token = socket.handshake.auth?.token as string | undefined;
      if (!token) return next(new Error('Missing token'));

      try {
        const decoded = await this.firebase.verifyIdToken(token);
        const user = await this.prisma.user.findUnique({
          where: { firebaseUid: decoded.uid },
          select: { id: true, fullName: true, fcmToken: true },
        });
        if (!user) return next(new Error('User not registered'));

        socket.userId = user.id;
        socket.fullName = user.fullName;
        socket.fcmToken = user.fcmToken;
        next();
      } catch {
        next(new Error('Unauthorized'));
      }
    });
  }

  handleConnection(client: AuthSocket) {
    this.logger.log(`Connected: ${client.id} (user: ${client.userId})`);
  }

  handleDisconnect(client: AuthSocket) {
    this.logger.log(`Disconnected: ${client.id}`);
  }

  @SubscribeMessage('join_room')
  async handleJoinRoom(
    @ConnectedSocket() client: AuthSocket,
    @MessageBody() requestId: string,
  ) {
    const request = await this.chat.getParticipantRequest(client.userId!, requestId);
    if (!request) {
      client.emit('error', { message: 'Not authorized to join this room' });
      return;
    }
    await client.join(requestId);
    client.emit('joined', { requestId });
  }

  @SubscribeMessage('leave_room')
  handleLeaveRoom(
    @ConnectedSocket() client: AuthSocket,
    @MessageBody() requestId: string,
  ) {
    client.leave(requestId);
    client.emit('left', { requestId });
  }

  @SubscribeMessage('send_message')
  @UsePipes(new ValidationPipe({ whitelist: true }))
  async handleSendMessage(
    @ConnectedSocket() client: AuthSocket,
    @MessageBody() dto: SendMessageDto,
  ) {
    const request = await this.chat.getParticipantRequest(client.userId!, dto.requestId);
    if (!request) {
      client.emit('error', { message: 'Not authorized for this request' });
      return;
    }

    const message = await this.chat.saveMessage(dto.requestId, client.userId!, dto.content);

    // Broadcast to room (including sender so they get the saved message back)
    this.server.to(dto.requestId).emit('new_message', message);

    // Push FCM to the other participant if they're not in the room
    const otherUserId =
      request.clientId === client.userId ? request.professionalId : request.clientId;

    if (otherUserId) {
      const roomSockets = await this.server.in(dto.requestId).fetchSockets();
      const otherConnected = roomSockets.some(
        (s) => (s as unknown as AuthSocket).userId === otherUserId,
      );

      if (!otherConnected) {
        const other = await this.prisma.user.findUnique({
          where: { id: otherUserId },
          select: { id: true, fcmToken: true },
        });
        if (other) {
          await this.notifs.push({
            userId: other.id,
            fcmToken: other.fcmToken,
            title: `Mensaje de ${client.fullName}`,
            body: dto.content.slice(0, 100),
            type: 'new_message',
            data: { requestId: dto.requestId },
          });
        }
      }
    }
  }
}
