import { ApiPropertyOptional } from '@nestjs/swagger';
import { Availability } from '@prisma/client';
import { Type } from 'class-transformer';
import { IsEnum, IsInt, IsOptional, IsString, Max, Min } from 'class-validator';

export class ListProfessionalsDto {
  @ApiPropertyOptional({ example: 'plomeria', description: 'Filter by category slug' })
  @IsString()
  @IsOptional()
  category?: string;

  @ApiPropertyOptional({ enum: Availability, description: 'Filter by availability status' })
  @IsEnum(Availability)
  @IsOptional()
  availability?: Availability;

  @ApiPropertyOptional({ default: 1, minimum: 1 })
  @Type(() => Number)
  @IsInt()
  @Min(1)
  @IsOptional()
  page?: number = 1;

  @ApiPropertyOptional({ default: 20, minimum: 1, maximum: 50 })
  @Type(() => Number)
  @IsInt()
  @Min(1)
  @Max(50)
  @IsOptional()
  limit?: number = 20;
}
