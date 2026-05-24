import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { Urgency } from '@prisma/client';
import { Type } from 'class-transformer';
import {
  ArrayMaxSize,
  IsArray,
  IsDateString,
  IsEnum,
  IsLatitude,
  IsLongitude,
  IsNotEmpty,
  IsOptional,
  IsString,
  IsUrl,
  MaxLength,
  MinLength,
} from 'class-validator';

export class CreateRequestDto {
  @ApiProperty({ example: 'Fuga de agua en el baño' })
  @IsString()
  @IsNotEmpty()
  @MinLength(5)
  @MaxLength(150)
  title: string;

  @ApiProperty({ example: 'Hay una fuga en la tubería debajo del lavamanos, lleva 2 días.' })
  @IsString()
  @IsNotEmpty()
  @MinLength(10)
  @MaxLength(1000)
  description: string;

  @ApiProperty({ example: 'uuid-of-category' })
  @IsString()
  @IsNotEmpty()
  categoryId: string;

  @ApiProperty({ example: -0.2299 })
  @IsLatitude()
  latitude: number;

  @ApiProperty({ example: -78.5249 })
  @IsLongitude()
  longitude: number;

  @ApiPropertyOptional({ example: 'Av. Amazonas N21-147, Quito' })
  @IsString()
  @MaxLength(300)
  @IsOptional()
  address?: string;

  @ApiPropertyOptional({ enum: Urgency, default: Urgency.NORMAL })
  @IsEnum(Urgency)
  @IsOptional()
  urgency?: Urgency;

  @ApiPropertyOptional({ description: 'ISO 8601 datetime for scheduled jobs' })
  @IsDateString()
  @IsOptional()
  scheduledAt?: string;

  @ApiPropertyOptional({ type: [String], description: 'Cloudinary URLs of photos (max 5)' })
  @IsArray()
  @ArrayMaxSize(5)
  @IsUrl({}, { each: true })
  @IsOptional()
  photos?: string[];
}
