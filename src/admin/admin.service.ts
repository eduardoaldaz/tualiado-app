import { Injectable, NotFoundException } from '@nestjs/common';
import { VerificationStatus } from '@prisma/client';
import { PrismaService } from '../common/prisma.service';
import { NotificationsService } from '../notifications/notifications.service';
import { ListUsersDto } from './dto/list-users.dto';
import { VerifyUserDto } from './dto/verify-user.dto';

@Injectable()
export class AdminService {
  constructor(
    private prisma: PrismaService,
    private notifs: NotificationsService,
  ) {}

  async listUsers(dto: ListUsersDto) {
    const { page = 1, limit = 30, role, verificationStatus } = dto;
    const skip = (page - 1) * limit;

    const where = {
      ...(role ? { role } : {}),
      ...(verificationStatus ? { verificationStatus } : {}),
    };

    const [data, total] = await this.prisma.$transaction([
      this.prisma.user.findMany({
        where,
        orderBy: { createdAt: 'desc' },
        skip,
        take: limit,
        select: {
          id: true,
          phone: true,
          email: true,
          fullName: true,
          avatarUrl: true,
          role: true,
          isVerified: true,
          verificationStatus: true,
          cedulaFrontUrl: true,
          cedulaBackUrl: true,
          isActive: true,
          createdAt: true,
        },
      }),
      this.prisma.user.count({ where }),
    ]);

    return { data, total, page, limit, pages: Math.ceil(total / limit) };
  }

  async verifyUser(userId: string, dto: VerifyUserDto) {
    const user = await this.prisma.user.findUnique({ where: { id: userId } });
    if (!user) throw new NotFoundException('User not found');

    const isApproved = dto.status === VerificationStatus.APPROVED;

    const updated = await this.prisma.user.update({
      where: { id: userId },
      data: {
        verificationStatus: dto.status,
        isVerified: isApproved,
      },
      select: {
        id: true,
        fullName: true,
        verificationStatus: true,
        isVerified: true,
      },
    });

    await this.notifs.push({
      userId: user.id,
      fcmToken: user.fcmToken,
      title: isApproved ? '¡Cuenta verificada!' : 'Verificación rechazada',
      body: isApproved
        ? 'Tu identidad fue verificada. Ya puedes usar Tualiado completo.'
        : `Tu verificación fue rechazada. ${dto.note ?? 'Revisa tus documentos.'}`,
      type: isApproved ? 'account_verified' : 'account_rejected',
      data: {},
    });

    return updated;
  }

  async toggleActive(userId: string) {
    const user = await this.prisma.user.findUnique({ where: { id: userId } });
    if (!user) throw new NotFoundException('User not found');

    return this.prisma.user.update({
      where: { id: userId },
      data: { isActive: !user.isActive },
      select: { id: true, fullName: true, isActive: true },
    });
  }

  async getStats() {
    const [
      totalUsers,
      totalProfessionals,
      pendingVerifications,
      requestsPending,
      requestsAccepted,
      requestsInProgress,
      requestsCompleted,
      requestsCancelled,
      totalReviews,
    ] = await this.prisma.$transaction([
      this.prisma.user.count(),
      this.prisma.professionalProfile.count(),
      this.prisma.user.count({
        where: { verificationStatus: 'PENDING', cedulaFrontUrl: { not: null } },
      }),
      this.prisma.serviceRequest.count({ where: { status: 'PENDING' } }),
      this.prisma.serviceRequest.count({ where: { status: 'ACCEPTED' } }),
      this.prisma.serviceRequest.count({ where: { status: 'IN_PROGRESS' } }),
      this.prisma.serviceRequest.count({ where: { status: 'COMPLETED' } }),
      this.prisma.serviceRequest.count({ where: { status: 'CANCELLED' } }),
      this.prisma.review.count(),
    ]);

    return {
      users: { total: totalUsers, professionals: totalProfessionals, pendingVerifications },
      requests: {
        PENDING: requestsPending,
        ACCEPTED: requestsAccepted,
        IN_PROGRESS: requestsInProgress,
        COMPLETED: requestsCompleted,
        CANCELLED: requestsCancelled,
      },
      totalReviews,
    };
  }
}
