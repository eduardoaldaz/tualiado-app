import { Controller, Get, Param, Query } from '@nestjs/common';
import { ApiOperation, ApiQuery, ApiTags } from '@nestjs/swagger';
import { Type } from 'class-transformer';
import { IsInt, IsOptional, Max, Min } from 'class-validator';
import { CategoriesService } from './categories.service';

class PhaseQuery {
  @Type(() => Number)
  @IsInt()
  @Min(1)
  @Max(3)
  @IsOptional()
  phase?: number;
}

@ApiTags('categories')
@Controller('categories')
export class CategoriesController {
  constructor(private cats: CategoriesService) {}

  @Get()
  @ApiOperation({ summary: 'List all active service categories' })
  @ApiQuery({ name: 'phase', required: false, type: Number })
  list(@Query() q: PhaseQuery) {
    return this.cats.list(q.phase);
  }

  @Get(':slug')
  @ApiOperation({ summary: 'Get category by slug with professional count' })
  getBySlug(@Param('slug') slug: string) {
    return this.cats.getBySlug(slug);
  }
}
