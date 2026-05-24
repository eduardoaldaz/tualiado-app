import { PartialType } from '@nestjs/mapped-types';
import { CreateProfessionalProfileDto } from './create-profile.dto';

export class UpdateProfessionalProfileDto extends PartialType(
  CreateProfessionalProfileDto,
) {}
