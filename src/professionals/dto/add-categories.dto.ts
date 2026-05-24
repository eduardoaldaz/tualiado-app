import { ApiProperty } from '@nestjs/swagger';
import { ArrayMaxSize, ArrayNotEmpty, IsArray, IsUUID } from 'class-validator';

export class AddCategoriesDto {
  @ApiProperty({
    type: [String],
    example: ['uuid-category-1', 'uuid-category-2'],
    description: 'IDs of service categories to add',
  })
  @IsArray()
  @ArrayNotEmpty()
  @ArrayMaxSize(10)
  @IsUUID('4', { each: true })
  categoryIds: string[];
}
