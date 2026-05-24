import { Injectable, NotFoundException } from '@nestjs/common';
import { PrismaService } from '../common/prisma.service';

@Injectable()
export class ChatService {
  constructor(private prisma: PrismaService) {}

  // Returns the request if the user is a participant, null otherwise
  async getParticipantRequest(userId: string, requestId: string) {
    return this.prisma.serviceRequest.findFirst({
      where: {
        id: requestId,
        OR: [{ clientId: userId }, { professionalId: userId }],
      },
      select: { id: true, clientId: true, professionalId: true },
    });
  }

  async saveMessage(requestId: string, senderId: string, content: string) {
    return this.prisma.message.create({
      data: { requestId, senderId, content },
      select: {
        id: true,
        content: true,
        sentAt: true,
        isRead: true,
        sender: { select: { id: true, fullName: true, avatarUrl: true } },
      },
    });
  }

  async getMessages(
    requestId: string,
    firebaseUid: string,
    page = 1,
    limit = 50,
  ) {
    const dbUser = await this.prisma.user.findUnique({ where: { firebaseUid } });
    if (!dbUser) throw new NotFoundException('User not found');
    const userId = dbUser.id;

    const request = await this.getParticipantRequest(userId, requestId);
    if (!request) throw new NotFoundException('Request not found or not a participant');

    const skip = (page - 1) * limit;

    const [data, total] = await this.prisma.$transaction([
      this.prisma.message.findMany({
        where: { requestId },
        orderBy: { sentAt: 'desc' },
        skip,
        take: limit,
        select: {
          id: true,
          content: true,
          sentAt: true,
          isRead: true,
          readAt: true,
          sender: { select: { id: true, fullName: true, avatarUrl: true } },
        },
      }),
      this.prisma.message.count({ where: { requestId } }),
    ]);

    // Mark unread messages from the other party as read
    await this.prisma.message.updateMany({
      where: { requestId, senderId: { not: userId }, isRead: false },
      data: { isRead: true, readAt: new Date() },
    });

    return { data: data.reverse(), total, page, limit };
  }
}
