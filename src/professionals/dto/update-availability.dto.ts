import { ApiProperty } from '@nestjs/swagger';
import { Availability } from '@prisma/client';
import { IsEnum } from 'class-validator';

export class UpdateAvailabilityDto {
  @ApiProperty({ enum: Availability, example: Availability.AVAILABLE })
  @IsEnum(Availability)
  availability: Availability;
}
