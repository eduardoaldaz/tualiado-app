import {
  ConflictException,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { UserRole } from '@prisma/client';
import { PrismaService } from '../common/prisma.service';
import { UploadService } from '../upload/upload.service';
import { AddCategoriesDto } from './dto/add-categories.dto';
import { CreateProfessionalProfileDto } from './dto/create-profile.dto';
import { ListProfessionalsDto } from './dto/list-professionals.dto';
import { UpdateAvailabilityDto } from './dto/update-availability.dto';
import { UpdateProfessionalProfileDto } from './dto/update-profile.dto';

const PROFILE_SELECT = {
  id: true,
  bio: true,
  yearsExperience: true,
  availability: true,
  avgRating: true,
  totalJobs: true,
  totalReviews: true,
  responseTimeAvg: true,
  isPremium: true,
  zoneCoverage: true,
  coverageRadius: true,
  createdAt: true,
  user: {
    select: {
      id: true,
      fullName: true,
      avatarUrl: true,
      isVerified: true,
      role: true,
    },
  },
  categories: {
    select: {
      category: { select: { id: true, name: true, slug: true, icon: true } },
    },
  },
  portfolioImages: {
    select: { id: true, imageUrl: true, caption: true, sortOrder: true },
    orderBy: { sortOrder: 'asc' as const },
  },
} as const;

@Injectable()
export class ProfessionalsService {
  constructor(
    private prisma: PrismaService,
    private upload: UploadService,
  ) {}

  // ── Public: list & get ────────────────────────────────────────────────────

  async list(dto: ListProfessionalsDto) {
    const { page = 1, limit = 20, category, availability } = dto;
    const skip = (page - 1) * limit;

    const where = {
      ...(availability ? { availability } : {}),
      ...(category
        ? {
            categories: {
              some: { category: { slug: category } },
            },
          }
        : {}),
    };

    const [data, total] = await this.prisma.$transaction([
      this.prisma.professionalProfile.findMany({
        where,
        select: PROFILE_SELECT,
        orderBy: [{ isPremium: 'desc' }, { avgRating: 'desc' }],
        skip,
        take: limit,
      }),
      this.prisma.professionalProfile.count({ where }),
    ]);

    return { data, total, page, limit, pages: Math.ceil(total / limit) };
  }

  async getByUserId(userId: string) {
    const profile = await this.prisma.professionalProfile.findUnique({
      where: { userId },
      select: PROFILE_SELECT,
    });
    if (!profile) throw new NotFoundException('Professional profile not found');
    return profile;
  }

  // ── Protected: my profile ─────────────────────────────────────────────────

  async createMyProfile(firebaseUid: string, dto: CreateProfessionalProfileDto) {
    const user = await this.requireUser(firebaseUid);

    const existing = await this.prisma.professionalProfile.findUnique({
      where: { userId: user.id },
    });
    if (existing) throw new ConflictException('Professional profile already exists');

    // CLIENT → BOTH (keeps client access), PROFESSIONAL stays PROFESSIONAL
    const newRole =
      user.role === UserRole.CLIENT ? UserRole.BOTH : user.role;

    const [profile] = await this.prisma.$transaction([
      this.prisma.professionalProfile.create({
        data: { userId: user.id, ...dto },
        select: PROFILE_SELECT,
      }),
      this.prisma.user.update({
        where: { id: user.id },
        data: { role: newRole },
      }),
    ]);

    return profile;
  }

  async updateMyProfile(firebaseUid: string, dto: UpdateProfessionalProfileDto) {
    const profile = await this.requireMyProfile(firebaseUid);
    return this.prisma.professionalProfile.update({
      where: { id: profile.id },
      data: dto,
      select: PROFILE_SELECT,
    });
  }

  async updateAvailability(firebaseUid: string, dto: UpdateAvailabilityDto) {
    const profile = await this.requireMyProfile(firebaseUid);
    return this.prisma.professionalProfile.update({
      where: { id: profile.id },
      data: { availability: dto.availability },
      select: { id: true, availability: true },
    });
  }

  // ── Categories ────────────────────────────────────────────────────────────

  async addCategories(firebaseUid: string, dto: AddCategoriesDto) {
    const profile = await this.requireMyProfile(firebaseUid);

    // Validate all categoryIds exist
    const found = await this.prisma.serviceCategory.findMany({
      where: { id: { in: dto.categoryIds } },
      select: { id: true },
    });
    if (found.length !== dto.categoryIds.length) {
      throw new NotFoundException('One or more category IDs not found');
    }

    // Upsert each — skip duplicates silently
    await this.prisma.$transaction(
      dto.categoryIds.map((categoryId) =>
        this.prisma.professionalCategory.upsert({
          where: { profileId_categoryId: { profileId: profile.id, categoryId } },
          create: { profileId: profile.id, categoryId },
          update: {},
        }),
      ),
    );

    return this.prisma.professionalProfile.findUnique({
      where: { id: profile.id },
      select: PROFILE_SELECT,
    });
  }

  async removeCategory(firebaseUid: string, categoryId: string) {
    const profile = await this.requireMyProfile(firebaseUid);

    const link = await this.prisma.professionalCategory.findUnique({
      where: {
        profileId_categoryId: { profileId: profile.id, categoryId },
      },
    });
    if (!link) throw new NotFoundException('Category not assigned to this profile');

    await this.prisma.professionalCategory.delete({
      where: { profileId_categoryId: { profileId: profile.id, categoryId } },
    });

    return { message: 'Category removed' };
  }

  // ── Portfolio ─────────────────────────────────────────────────────────────

  async addPortfolioImage(
    firebaseUid: string,
    file: Express.Multer.File,
    caption?: string,
  ) {
    const profile = await this.requireMyProfile(firebaseUid);

    const count = await this.prisma.portfolioImage.count({
      where: { profileId: profile.id },
    });
    if (count >= 20) {
      throw new ConflictException('Maximum 20 portfolio images allowed');
    }

    const { url } = await this.upload.uploadImage(
      file.buffer,
      `portfolio/${profile.id}`,
    );

    return this.prisma.portfolioImage.create({
      data: {
        profileId: profile.id,
        imageUrl: url,
        caption: caption ?? null,
        sortOrder: count,
      },
      select: { id: true, imageUrl: true, caption: true, sortOrder: true },
    });
  }

  async removePortfolioImage(firebaseUid: string, imageId: string) {
    const profile = await this.requireMyProfile(firebaseUid);

    const image = await this.prisma.portfolioImage.findUnique({
      where: { id: imageId },
    });
    if (!image || image.profileId !== profile.id) {
      throw new NotFoundException('Portfolio image not found');
    }

    await this.prisma.portfolioImage.delete({ where: { id: imageId } });
    return { message: 'Image deleted' };
  }

  // ── Helpers ───────────────────────────────────────────────────────────────

  private async requireUser(firebaseUid: string) {
    const user = await this.prisma.user.findUnique({ where: { firebaseUid } });
    if (!user) throw new NotFoundException('User not found');
    return user;
  }

  private async requireMyProfile(firebaseUid: string) {
    const user = await this.requireUser(firebaseUid);
    const profile = await this.prisma.professionalProfile.findUnique({
      where: { userId: user.id },
      select: { id: true },
    });
    if (!profile) throw new NotFoundException('Professional profile not found');
    return profile;
  }
}
