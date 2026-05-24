import {
  BadRequestException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { PrismaService } from '../common/prisma.service';
import { UploadService } from '../upload/upload.service';
import { UpdateProfileDto } from './dto/update-profile.dto';

// Selección privada: para el propio usuario
const PRIVATE_SELECT = {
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
  cedulaFrontUrl: true,
  cedulaBackUrl: true,
  lastLoginAt: true,
  createdAt: true,
  updatedAt: true,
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
      categories: {
        select: {
          category: { select: { id: true, name: true, slug: true, icon: true } },
        },
      },
    },
  },
} as const;

// Selección pública: para otros usuarios que ven el perfil
const PUBLIC_SELECT = {
  id: true,
  fullName: true,
  avatarUrl: true,
  role: true,
  isVerified: true,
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
      categories: {
        select: {
          category: { select: { id: true, name: true, slug: true, icon: true } },
        },
      },
      portfolioImages: {
        select: { id: true, imageUrl: true, caption: true, sortOrder: true },
        orderBy: { sortOrder: 'asc' as const },
        take: 12,
      },
    },
  },
} as const;

@Injectable()
export class UsersService {
  constructor(
    private prisma: PrismaService,
    private upload: UploadService,
  ) {}

  async getMyProfile(firebaseUid: string) {
    const user = await this.prisma.user.findUnique({
      where: { firebaseUid },
      select: PRIVATE_SELECT,
    });
    if (!user) throw new NotFoundException('User not found');
    return user;
  }

  async getPublicProfile(userId: string) {
    const user = await this.prisma.user.findUnique({
      where: { id: userId },
      select: PUBLIC_SELECT,
    });
    if (!user) throw new NotFoundException('User not found');
    return user;
  }

  async updateProfile(firebaseUid: string, dto: UpdateProfileDto) {
    await this.requireUser(firebaseUid);
    return this.prisma.user.update({
      where: { firebaseUid },
      data: dto,
      select: PRIVATE_SELECT,
    });
  }

  async uploadAvatar(firebaseUid: string, file: Express.Multer.File) {
    await this.requireUser(firebaseUid);
    const { url } = await this.upload.uploadImage(file.buffer, 'avatars', {
      transformation: [{ width: 400, height: 400, crop: 'fill', gravity: 'face' }],
    });
    return this.prisma.user.update({
      where: { firebaseUid },
      data: { avatarUrl: url },
      select: { id: true, avatarUrl: true },
    });
  }

  async uploadCedula(
    firebaseUid: string,
    front?: Express.Multer.File,
    back?: Express.Multer.File,
  ) {
    if (!front || !back) {
      throw new BadRequestException(
        'Both front and back cedula photos are required',
      );
    }

    const user = await this.requireUser(firebaseUid);

    const [frontResult, backResult] = await Promise.all([
      this.upload.uploadImage(front.buffer, `cedulas/${user.id}`, {
        public_id: 'front',
        overwrite: true,
      }),
      this.upload.uploadImage(back.buffer, `cedulas/${user.id}`, {
        public_id: 'back',
        overwrite: true,
      }),
    ]);

    return this.prisma.user.update({
      where: { firebaseUid },
      data: {
        cedulaFrontUrl: frontResult.url,
        cedulaBackUrl: backResult.url,
      },
      select: {
        id: true,
        cedulaFrontUrl: true,
        cedulaBackUrl: true,
        verificationStatus: true,
      },
    });
  }

  private async requireUser(firebaseUid: string) {
    const user = await this.prisma.user.findUnique({ where: { firebaseUid } });
    if (!user) throw new NotFoundException('User not found');
    return user;
  }
}
