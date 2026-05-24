import { ApiProperty, ApiPropertyOptional } from '@nestjs/swagger';
import { UserRole } from '@prisma/client';
import {
  IsEnum,
  IsNotEmpty,
  IsOptional,
  IsString,
  Matches,
  MaxLength,
  MinLength,
} from 'class-validator';

export class RegisterDto {
  @ApiProperty({ example: 'Juan Pérez González' })
  @IsString()
  @IsNotEmpty()
  @MinLength(2)
  @MaxLength(100)
  fullName: string;

  @ApiProperty({ example: '1712345678', description: 'Cédula de identidad ecuatoriana (10 dígitos)' })
  @IsString()
  @Matches(/^\d{10}$/, { message: 'cedulaNumber must be exactly 10 digits' })
  cedulaNumber: string;

  @ApiPropertyOptional({ enum: [UserRole.CLIENT, UserRole.PROFESSIONAL], default: UserRole.CLIENT })
  @IsEnum([UserRole.CLIENT, UserRole.PROFESSIONAL], {
    message: 'role must be CLIENT or PROFESSIONAL',
  })
  @IsOptional()
  role?: UserRole;
}
