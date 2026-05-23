import { Injectable, Logger, NotFoundException } from '@nestjs/common';
import * as admin from 'firebase-admin';
import { PrismaService } from '../common/prisma.service';
import { ListNotificationsDto } from './dto/list-notifications.dto';

export interface NotificationPayload {
  userId: string;
  title: string;
  body: string;
  type: string;
  data?: Record<string, string>;
  fcmToken?: string | null;
}

@Injectable()
export class NotificationsService {
  private readonly logger = new Logger(NotificationsService.name);

  constructor(private prisma: PrismaService) {}

  // ── Internal: called from other services ─────────────────────────────────

  async push(payload: NotificationPayload) {
    // Save in-app notification
    await this.prisma.notification.create({
      data: {
        userId: payload.userId,
        title: payload.title,
        body: payload.body,
        type: payload.type,
        data: payload.data ?? {},
      },
    });

    // Send FCM push if token is available
    if (payload.fcmToken) {
      try {
        await admin.messaging().send({
          token: payload.fcmToken,
          notification: { title: payload.title, body: payload.body },
          data: { type: payload.type, ...(payload.data ?? {}) },
          android: { priority: 'high' },
          apns: { payload: { aps: { sound: 'default' } } },
        });
      } catch (err) {
        // FCM failure is non-fatal — token may be stale
        this.logger.warn(`FCM send failed for user ${payload.userId}: ${err.message}`);
      }
    }
  }

  // ── REST endpoints ────────────────────────────────────────────────────────

  async list(firebaseUid: string, dto: ListNotificationsDto) {
    const user = await this.requireUser(firebaseUid);
    const { page = 1, limit = 30, isRead } = dto;
    const skip = (page - 1) * limit;

    const where = {
      userId: user.id,
      ...(isRead !== undefined ? { isRead } : {}),
    };

    const [data, total, unread] = await this.prisma.$transaction([
      this.prisma.notification.findMany({
        where,
        orderBy: { createdAt: 'desc' },
        skip,
        take: limit,
        select: {
          id: true,
          title: true,
          body: true,
          type: true,
          data: true,
          isRead: true,
          readAt: true,
          createdAt: true,
        },
      }),
      this.prisma.notification.count({ where }),
      this.prisma.notification.count({ where: { userId: user.id, isRead: false } }),
    ]);

    return { data, total, unread, page, limit, pages: Math.ceil(total / limit) };
  }

  async markRead(firebaseUid: string, notificationId: string) {
    const user = await this.requireUser(firebaseUid);
    const notif = await this.prisma.notification.findUnique({
      where: { id: notificationId },
    });
    if (!notif || notif.userId !== user.id) {
      throw new NotFoundException('Notification not found');
    }
    return this.prisma.notification.update({
      where: { id: notificationId },
      data: { isRead: true, readAt: new Date() },
      select: { id: true, isRead: true, readAt: true },
    });
  }

  async markAllRead(firebaseUid: string) {
    const user = await this.requireUser(firebaseUid);
    const { count } = await this.prisma.notification.updateMany({
      where: { userId: user.id, isRead: false },
      data: { isRead: true, readAt: new Date() },
    });
    return { updated: count };
  }

  private async requireUser(firebaseUid: string) {
    const user = await this.prisma.user.findUnique({ where: { firebaseUid } });
    if (!user) throw new NotFoundException('User not found');
    return user;
  }
}
