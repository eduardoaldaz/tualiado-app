import { Injectable, NotFoundException } from '@nestjs/common';
import { PrismaService } from '../common/prisma.service';

const CATEGORY_SELECT = {
  id: true,
  name: true,
  slug: true,
  icon: true,
  description: true,
  phase: true,
  sortOrder: true,
  _count: { select: { professionals: true } },
} as const;

@Injectable()
export class CategoriesService {
  constructor(private prisma: PrismaService) {}

  list(phase?: number) {
    return this.prisma.serviceCategory.findMany({
      where: { isActive: true, ...(phase ? { phase } : {}) },
      orderBy: [{ phase: 'asc' }, { sortOrder: 'asc' }],
      select: CATEGORY_SELECT,
    });
  }

  async getBySlug(slug: string) {
    const cat = await this.prisma.serviceCategory.findUnique({
      where: { slug },
      select: CATEGORY_SELECT,
    });
    if (!cat) throw new NotFoundException('Category not found');
    return cat;
  }
}
