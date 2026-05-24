import {
  ConflictException,
  ForbiddenException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { PrismaService } from '../common/prisma.service';
import { NotificationsService } from '../notifications/notifications.service';
import { CreateReviewDto } from './dto/create-review.dto';

@Injectable()
export class ReviewsService {
  constructor(
    private prisma: PrismaService,
    private notifs: NotificationsService,
  ) {}

  async create(firebaseUid: string, dto: CreateReviewDto) {
    const author = await this.requireUser(firebaseUid);

    const request = await this.prisma.serviceRequest.findUnique({
      where: { id: dto.requestId },
      include: { review: true },
    });

    if (!request) throw new NotFoundException('Request not found');
    if (request.status !== 'COMPLETED') {
      throw new ForbiddenException('Can only review completed requests');
    }
    if (request.clientId !== author.id) {
      throw new ForbiddenException('Only the client can leave a review');
    }
    if (request.review) {
      throw new ConflictException('Review already exists for this request');
    }
    if (!request.professionalId) {
      throw new ForbiddenException('No professional assigned to this request');
    }

    const review = await this.prisma.review.create({
      data: {
        requestId: dto.requestId,
        authorId: author.id,
        targetId: request.professionalId,
        rating: dto.rating,
        comment: dto.comment ?? null,
        photos: dto.photos ?? [],
      },
      select: {
        id: true,
        rating: true,
        comment: true,
        photos: true,
        createdAt: true,
        author: { select: { id: true, fullName: true, avatarUrl: true } },
        target: { select: { id: true, fullName: true } },
      },
    });

    // Recalculate professional avg rating
    await this.recalcRating(request.professionalId);

    // Notify professional
    const professional = await this.prisma.user.findUnique({
      where: { id: request.professionalId },
    });
    if (professional) {
      await this.notifs.push({
        userId: professional.id,
        fcmToken: professional.fcmToken,
        title: 'Nueva reseña recibida',
        body: `${author.fullName} te dejó ${dto.rating} ⭐`,
        type: 'new_review',
        data: { requestId: dto.requestId, reviewId: review.id },
      });
    }

    return review;
  }

  async listForUser(userId: string, page = 1, limit = 20) {
    const user = await this.prisma.user.findUnique({ where: { id: userId } });
    if (!user) throw new NotFoundException('User not found');

    const skip = (page - 1) * limit;
    const where = { targetId: userId };

    const [data, total] = await this.prisma.$transaction([
      this.prisma.review.findMany({
        where,
        orderBy: { createdAt: 'desc' },
        skip,
        take: limit,
        select: {
          id: true,
          rating: true,
          comment: true,
          photos: true,
          createdAt: true,
          author: { select: { id: true, fullName: true, avatarUrl: true } },
        },
      }),
      this.prisma.review.count({ where }),
    ]);

    return { data, total, page, limit, pages: Math.ceil(total / limit) };
  }

  // ── Helpers ───────────────────────────────────────────────────────────────

  private async recalcRating(professionalUserId: string) {
    const profile = await this.prisma.professionalProfile.findUnique({
      where: { userId: professionalUserId },
    });
    if (!profile) return;

    const result = await this.prisma.review.aggregate({
      where: { targetId: professionalUserId },
      _avg: { rating: true },
      _count: { rating: true },
    });

    await this.prisma.professionalProfile.update({
      where: { id: profile.id },
      data: {
        avgRating: result._avg.rating ?? 0,
        totalReviews: result._count.rating,
      },
    });
  }

  private async requireUser(firebaseUid: string) {
    const user = await this.prisma.user.findUnique({ where: { firebaseUid } });
    if (!user) throw new NotFoundException('User not found');
    return user;
  }
}
