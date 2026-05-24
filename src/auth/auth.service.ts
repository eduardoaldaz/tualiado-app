import {
  ConflictException,
  Injectable,
  NotFoundException,
  UnprocessableEntityException,
} from '@nestjs/common';
import { DecodedIdToken } from 'firebase-admin/auth';
import { UserRole } from '@prisma/client';
import { PrismaService } from '../common/prisma.service';
import { RegisterDto } from './dto/register.dto';

const USER_SELECT = {
  id: true,
  phone: true,
  email: true,
  fullName: true,
  avatarUrl: true,
  role: true,
  isVerified: true,
  verificationStatus: true,
  isActive: true,
  latitude: true,
  longitude: true,
  lastLoginAt: true,
  createdAt: true,
  professionalProfile: {
    select: {
      id: true,
      bio: true,
      yearsExperience: true,
      availability: true,
      avgRating: true,
      totalJobs: true,
      totalReviews: true,
      isPremium: true,
      zoneCoverage: true,
      coverageRadius: true,
    },
  },
} as const;

@Injectable()
export class AuthService {
  constructor(private prisma: PrismaService) {}

  async register(decodedToken: DecodedIdToken, dto: RegisterDto) {
    const phone = decodedToken.phone_number;
    if (!phone) {
      throw new UnprocessableEntityException(
        'Firebase account must have a verified phone number',
      );
    }

    const existing = await this.prisma.user.findUnique({
      where: { firebaseUid: decodedToken.uid },
    });

    if (existing) {
      throw new ConflictException('User already registered');
    }

    return this.prisma.user.create({
      data: {
        firebaseUid: decodedToken.uid,
        phone,
        email: decodedToken.email ?? null,
        fullName: dto.fullName,
        cedulaNumber: dto.cedulaNumber,
        role: dto.role ?? UserRole.CLIENT,
        lastLoginAt: new Date(),
      },
      select: USER_SELECT,
    });
  }

  async login(decodedToken: DecodedIdToken) {
    const user = await this.prisma.user.findUnique({
      where: { firebaseUid: decodedToken.uid },
      select: USER_SELECT,
    });

    if (!user) {
      throw new NotFoundException(
        'User not registered. Complete registration first.',
      );
    }

    // Update lastLoginAt without blocking the response
    this.prisma.user
      .update({
        where: { firebaseUid: decodedToken.uid },
        data: { lastLoginAt: new Date() },
      })
      .catch(() => null);

    return user;
  }

  async getMe(firebaseUid: string) {
    const user = await this.prisma.user.findUnique({
      where: { firebaseUid },
      select: USER_SELECT,
    });

    if (!user) {
      throw new NotFoundException('User not found');
    }

    return user;
  }

  async updateFcmToken(firebaseUid: string, fcmToken: string) {
    const user = await this.prisma.user.findUnique({ where: { firebaseUid } });
    if (!user) throw new NotFoundException('User not found');

    return this.prisma.user.update({
      where: { firebaseUid },
      data: { fcmToken },
      select: { id: true, fcmToken: true },
    });
  }
}
