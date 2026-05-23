import { ApiPropertyOptional } from '@nestjs/swagger';
import { IsOptional, IsString, MaxLength } from 'class-validator';

export class CancelRequestDto {
  @ApiPropertyOptional({ example: 'Ya encontré otro profesional' })
  @IsString()
  @MaxLength(300)
  @IsOptional()
  reason?: string;
}
