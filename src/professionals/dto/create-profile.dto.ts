import { ApiPropertyOptional } from '@nestjs/swagger';
import { IsInt, IsOptional, IsString, Max, MaxLength, Min } from 'class-validator';

export class CreateProfessionalProfileDto {
  @ApiPropertyOptional({ example: 'Plomero con 10 años de experiencia en Quito norte.' })
  @IsString()
  @MaxLength(500)
  @IsOptional()
  bio?: string;

  @ApiPropertyOptional({ example: 10, minimum: 0, maximum: 50 })
  @IsInt()
  @Min(0)
  @Max(50)
  @IsOptional()
  yearsExperience?: number;

  @ApiPropertyOptional({ example: 'Norte de Quito — Carcelén, Cotocollao, El Condado' })
  @IsString()
  @MaxLength(200)
  @IsOptional()
  zoneCoverage?: string;

  @ApiPropertyOptional({ example: 15, description: 'Coverage radius in km', default: 10 })
  @IsInt()
  @Min(1)
  @Max(100)
  @IsOptional()
  coverageRadius?: number;
}
