import {
  BadRequestException,
  ForbiddenException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { RequestStatus, UserRole } from '@prisma/client';
import { PrismaService } from '../common/prisma.service';
import { NotificationsService } from '../notifications/notifications.service';
import { CancelRequestDto } from './dto/cancel-request.dto';
import { CreateRequestDto } from './dto/create-request.dto';
import { ListRequestsDto } from './dto/list-requests.dto';

const REQUEST_SELECT = {
  id: true,
  title: true,
  description: true,
  photos: true,
  latitude: true,
  longitude: true,
  address: true,
  status: true,
  urgency: true,
  scheduledAt: true,
  acceptedAt: true,
  startedAt: true,
  completedAt: true,
  cancelledAt: true,
  cancellationReason: true,
  createdAt: true,
  updatedAt: true,
  category: { select: { id: true, name: true, slug: true, icon: true } },
  client: { select: { id: true, fullName: true, avatarUrl: true, phone: true } },
  professional: { select: { id: true, fullName: true, avatarUrl: true, phone: true } },
  review: { select: { id: true, rating: true, comment: true, createdAt: true } },
} as const;

@Injectable()
export class RequestsService {
  constructor(
    private prisma: PrismaService,
    private notifs: NotificationsService,
  ) {}

  // ── Create ────────────────────────────────────────────────────────────────

  async create(firebaseUid: string, dto: CreateRequestDto) {
    const user = await this.requireUser(firebaseUid);

    if (user.role === UserRole.PROFESSIONAL) {
      throw new ForbiddenException('Pure professionals cannot create requests. Use a CLIENT or BOTH account.');
    }

    const category = await this.prisma.serviceCategory.findUnique({
      where: { id: dto.categoryId },
    });
    if (!category) throw new NotFoundException('Category not found');

    return this.prisma.serviceRequest.create({
      data: {
        clientId: user.id,
        categoryId: dto.categoryId,
        title: dto.title,
        description: dto.description,
        latitude: dto.latitude,
        longitude: dto.longitude,
        address: dto.address ?? null,
        urgency: dto.urgency,
        scheduledAt: dto.scheduledAt ? new Date(dto.scheduledAt) : null,
        photos: dto.photos ?? [],
      },
      select: REQUEST_SELECT,
    });
  }

  // ── List ──────────────────────────────────────────────────────────────────

  async listMine(firebaseUid: string, dto: ListRequestsDto) {
    const user = await this.requireUser(firebaseUid);
    return this.paginate({ clientId: user.id }, dto);
  }

  async listReceived(firebaseUid: string, dto: ListRequestsDto) {
    const user = await this.requireUser(firebaseUid);
    return this.paginate({ professionalId: user.id }, dto);
  }

  async listAvailable(firebaseUid: string, dto: ListRequestsDto) {
    const user = await this.requireUser(firebaseUid);

    const profile = await this.prisma.professionalProfile.findUnique({
      where: { userId: user.id },
      select: {
        coverageRadius: true,
        categories: { select: { categoryId: true } },
      },
    });
    if (!profile) throw new ForbiddenException('Professional profile required');

    const categoryIds = profile.categories.map((c) => c.categoryId);

    // Bounding box from user location (approximate, good enough for MVP)
    const where: any = {
      status: RequestStatus.PENDING,
      professionalId: null,
      ...(categoryIds.length ? { categoryId: { in: categoryIds } } : {}),
    };

    if (user.latitude && user.longitude) {
      const kmPerDegLat = 111;
      const kmPerDegLng = 111 * Math.cos((user.latitude * Math.PI) / 180);
      const latDelta = profile.coverageRadius / kmPerDegLat;
      const lngDelta = profile.coverageRadius / kmPerDegLng;

      where.latitude = { gte: user.latitude - latDelta, lte: user.latitude + latDelta };
      where.longitude = { gte: user.longitude - lngDelta, lte: user.longitude + lngDelta };
    }

    return this.paginate(
      where,
      dto,
      [{ urgency: 'desc' }, { createdAt: 'desc' }],
    );
  }

  // ── Get one ───────────────────────────────────────────────────────────────

  async getById(firebaseUid: string, requestId: string) {
    const user = await this.requireUser(firebaseUid);
    const request = await this.prisma.serviceRequest.findUnique({
      where: { id: requestId },
      select: REQUEST_SELECT,
    });

    if (!request) throw new NotFoundException('Request not found');

    const isParticipant =
      request.client.id === user.id || request.professional?.id === user.id;
    if (!isParticipant) throw new ForbiddenException('Not a participant in this request');

    return request;
  }

  // ── State transitions ─────────────────────────────────────────────────────

  async accept(firebaseUid: string, requestId: string) {
    const user = await this.requireUser(firebaseUid);

    if (user.role === UserRole.CLIENT) {
      throw new ForbiddenException('Only professionals can accept requests');
    }

    const profile = await this.prisma.professionalProfile.findUnique({
      where: { userId: user.id },
    });
    if (!profile) throw new ForbiddenException('Professional profile required');

    const request = await this.requireRequest(requestId, RequestStatus.PENDING);
    if (request.clientId === user.id) {
      throw new ForbiddenException('Cannot accept your own request');
    }

    const updated = await this.prisma.serviceRequest.update({
      where: { id: requestId },
      data: {
        professionalId: user.id,
        status: RequestStatus.ACCEPTED,
        acceptedAt: new Date(),
      },
      select: REQUEST_SELECT,
    });

    // Notify client
    const client = await this.prisma.user.findUnique({ where: { id: request.clientId } });
    if (client) {
      await this.notifs.push({
        userId: client.id,
        fcmToken: client.fcmToken,
        title: '¡Tu solicitud fue aceptada!',
        body: `${user.fullName} acepta tu solicitud "${request.title}"`,
        type: 'request_accepted',
        data: { requestId },
      });
    }

    return updated;
  }

  async start(firebaseUid: string, requestId: string) {
    const user = await this.requireUser(firebaseUid);
    const request = await this.requireRequest(requestId, RequestStatus.ACCEPTED);

    if (request.professionalId !== user.id) {
      throw new ForbiddenException('Only the assigned professional can start this request');
    }

    const updated = await this.prisma.serviceRequest.update({
      where: { id: requestId },
      data: { status: RequestStatus.IN_PROGRESS, startedAt: new Date() },
      select: REQUEST_SELECT,
    });

    const client = await this.prisma.user.findUnique({ where: { id: request.clientId } });
    if (client) {
      await this.notifs.push({
        userId: client.id,
        fcmToken: client.fcmToken,
        title: 'El trabajo ha comenzado',
        body: `${user.fullName} comenzó a trabajar en "${request.title}"`,
        type: 'request_started',
        data: { requestId },
      });
    }

    return updated;
  }

  async complete(firebaseUid: string, requestId: string) {
    const user = await this.requireUser(firebaseUid);
    const request = await this.requireRequest(requestId, RequestStatus.IN_PROGRESS);

    if (request.professionalId !== user.id) {
      throw new ForbiddenException('Only the assigned professional can complete this request');
    }

    const updated = await this.prisma.serviceRequest.update({
      where: { id: requestId },
      data: { status: RequestStatus.COMPLETED, completedAt: new Date() },
      select: { ...REQUEST_SELECT, client: { select: { id: true, fullName: true, fcmToken: true } } },
    });

    const proProfile = await this.prisma.professionalProfile.findUnique({
      where: { userId: user.id },
    });
    if (proProfile) {
      await this.prisma.professionalProfile.update({
        where: { id: proProfile.id },
        data: { totalJobs: { increment: 1 } },
      });
    }

    const client = await this.prisma.user.findUnique({ where: { id: request.clientId } });
    if (client) {
      await this.notifs.push({
        userId: client.id,
        fcmToken: client.fcmToken,
        title: '¡Trabajo completado!',
        body: `${user.fullName} completó "${request.title}". ¡Déjale una reseña!`,
        type: 'request_completed',
        data: { requestId },
      });
    }

    return updated;
  }

  async cancel(firebaseUid: string, requestId: string, dto: CancelRequestDto) {
    const user = await this.requireUser(firebaseUid);
    const request = await this.prisma.serviceRequest.findUnique({
      where: { id: requestId },
    });

    if (!request) throw new NotFoundException('Request not found');

    const isClient = request.clientId === user.id;
    const isProfessional = request.professionalId === user.id;
    if (!isClient && !isProfessional) {
      throw new ForbiddenException('Not a participant in this request');
    }

    const cancellableStatuses: RequestStatus[] = isClient
      ? [RequestStatus.PENDING, RequestStatus.ACCEPTED]
      : [RequestStatus.ACCEPTED, RequestStatus.IN_PROGRESS];

    if (!cancellableStatuses.includes(request.status)) {
      throw new BadRequestException(
        `Cannot cancel a request with status ${request.status}`,
      );
    }

    const updated = await this.prisma.serviceRequest.update({
      where: { id: requestId },
      data: {
        status: RequestStatus.CANCELLED,
        cancelledAt: new Date(),
        cancellationReason: dto.reason ?? null,
      },
      select: REQUEST_SELECT,
    });

    // Notify the other party
    const otherUserId = isClient ? request.professionalId : request.clientId;
    if (otherUserId) {
      const other = await this.prisma.user.findUnique({ where: { id: otherUserId } });
      if (other) {
        await this.notifs.push({
          userId: other.id,
          fcmToken: other.fcmToken,
          title: 'Solicitud cancelada',
          body: `${user.fullName} canceló "${request.title}"`,
          type: 'request_cancelled',
          data: { requestId },
        });
      }
    }

    return updated;
  }

  // ── Helpers ───────────────────────────────────────────────────────────────

  private async paginate(
    where: any,
    dto: ListRequestsDto,
    orderBy: any = [{ createdAt: 'desc' }],
  ) {
    const { page = 1, limit = 20, status } = dto;
    const skip = (page - 1) * limit;
    const fullWhere = { ...where, ...(status ? { status } : {}) };

    const [data, total] = await this.prisma.$transaction([
      this.prisma.serviceRequest.findMany({
        where: fullWhere,
        select: REQUEST_SELECT,
        orderBy,
        skip,
        take: limit,
      }),
      this.prisma.serviceRequest.count({ where: fullWhere }),
    ]);

    return { data, total, page, limit, pages: Math.ceil(total / limit) };
  }

  private async requireUser(firebaseUid: string) {
    const user = await this.prisma.user.findUnique({ where: { firebaseUid } });
    if (!user) throw new NotFoundException('User not found');
    return user;
  }

  private async requireRequest(requestId: string, expectedStatus: RequestStatus) {
    const request = await this.prisma.serviceRequest.findUnique({
      where: { id: requestId },
    });
    if (!request) throw new NotFoundException('Request not found');
    if (request.status !== expectedStatus) {
      throw new BadRequestException(
        `Request must be ${expectedStatus}, current status: ${request.status}`,
      );
    }
    return request;
  }
}
