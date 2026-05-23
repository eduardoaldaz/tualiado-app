import {
  Controller,
  HttpCode,
  HttpStatus,
  Post,
  Query,
  UploadedFile,
  UseGuards,
  UseInterceptors,
} from '@nestjs/common';
import { FileInterceptor } from '@nestjs/platform-express';
import {
  ApiBearerAuth,
  ApiBody,
  ApiConsumes,
  ApiOperation,
  ApiTags,
} from '@nestjs/swagger';
import { FirebaseAuthGuard } from '../auth/guards/firebase-auth.guard';
import { UploadService } from './upload.service';

const IMAGE_FILTER = (_req: any, file: Express.Multer.File, cb: Function) => {
  if (!/^image\/(jpeg|png|webp)$/.test(file.mimetype)) {
    return cb(new Error('Only JPEG, PNG and WebP images are allowed'), false);
  }
  cb(null, true);
};

@ApiTags('upload')
@ApiBearerAuth()
@UseGuards(FirebaseAuthGuard)
@Controller('upload')
export class UploadController {
  constructor(private svc: UploadService) {}

  @Post('image')
  @HttpCode(HttpStatus.OK)
  @UseInterceptors(
    FileInterceptor('image', {
      limits: { fileSize: 10 * 1024 * 1024 },
      fileFilter: IMAGE_FILTER,
    }),
  )
  @ApiConsumes('multipart/form-data')
  @ApiBody({
    schema: {
      type: 'object',
      required: ['image'],
      properties: { image: { type: 'string', format: 'binary' } },
    },
  })
  @ApiOperation({ summary: 'Upload any image and get a Cloudinary URL back (max 10MB)' })
  upload(
    @UploadedFile() file: Express.Multer.File,
    @Query('folder') folder = 'general',
  ) {
    return this.svc.uploadImage(file.buffer, folder);
  }
}
