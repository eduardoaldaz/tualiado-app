import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import {
  ArrayMaxSize,
  IsArray,
  IsInt,
  IsNotEmpty,
  IsOptional,
  IsString,
  IsUrl,
  Max,
  MaxLength,
  Min,
} from 'class-validator';

export class CreateReviewDto {
  @ApiProperty({ example: 'uuid-of-completed-request' })
  @IsString()
  @IsNotEmpty()
  requestId: string;

  @ApiProperty({ example: 5, minimum: 1, maximum: 5 })
  @IsInt()
  @Min(1)
  @Max(5)
  rating: number;

  @ApiPropertyOptional({ example: 'Excelente trabajo, muy puntual y prolijo.' })
  @IsString()
  @MaxLength(500)
  @IsOptional()
  comment?: string;

  @ApiPropertyOptional({ type: [String], description: 'Photo URLs (max 3)' })
  @IsArray()
  @ArrayMaxSize(3)
  @IsUrl({}, { each: true })
  @IsOptional()
  photos?: string[];
}
