import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { VerificationStatus } from '@prisma/client';
import { IsEnum, IsOptional, IsString, MaxLength } from 'class-validator';

export class VerifyUserDto {
  @ApiProperty({ enum: [VerificationStatus.APPROVED, VerificationStatus.REJECTED] })
  @IsEnum([VerificationStatus.APPROVED, VerificationStatus.REJECTED])
  status: VerificationStatus;

  @ApiPropertyOptional({ description: 'Rejection reason (required when rejecting)' })
  @IsString()
  @MaxLength(300)
  @IsOptional()
  note?: string;
}
