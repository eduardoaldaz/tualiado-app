import {
  Body,
  Controller,
  Get,
  HttpCode,
  HttpStatus,
  Param,
  ParseUUIDPipe,
  Patch,
  Post,
  UploadedFile,
  UploadedFiles,
  UseGuards,
  UseInterceptors,
} from '@nestjs/common';
import { FileFieldsInterceptor, FileInterceptor } from '@nestjs/platform-express';
import {
  ApiBearerAuth,
  ApiBody,
  ApiConsumes,
  ApiOperation,
  ApiResponse,
  ApiTags,
} from '@nestjs/swagger';
import { DecodedIdToken } from 'firebase-admin/auth';
import { CurrentUser } from '../auth/decorators/current-user.decorator';
import { FirebaseAuthGuard } from '../auth/guards/firebase-auth.guard';
import { UpdateProfileDto } from './dto/update-profile.dto';
import { UsersService } from './users.service';

const IMAGE_FILTER = (_req: any, file: Express.Multer.File, cb: Function) => {
  if (!/^image\/(jpeg|png|webp)$/.test(file.mimetype)) {
    return cb(new Error('Only JPEG, PNG and WebP images are allowed'), false);
  }
  cb(null, true);
};

@ApiTags('users')
@Controller('users')
export class UsersController {
  constructor(private users: UsersService) {}

  @Get('me')
  @UseGuards(FirebaseAuthGuard)
  @ApiBearerAuth()
  @ApiOperation({ summary: 'Get my full profile' })
  getMyProfile(@CurrentUser() token: DecodedIdToken) {
    return this.users.getMyProfile(token.uid);
  }

  @Patch('me')
  @UseGuards(FirebaseAuthGuard)
  @ApiBearerAuth()
  @ApiOperation({ summary: 'Update my profile (name, email, location)' })
  updateProfile(
    @CurrentUser() token: DecodedIdToken,
    @Body() dto: UpdateProfileDto,
  ) {
    return this.users.updateProfile(token.uid, dto);
  }

  @Post('me/avatar')
  @UseGuards(FirebaseAuthGuard)
  @ApiBearerAuth()
  @HttpCode(HttpStatus.OK)
  @UseInterceptors(
    FileInterceptor('avatar', {
      limits: { fileSize: 5 * 1024 * 1024 },
      fileFilter: IMAGE_FILTER,
    }),
  )
  @ApiConsumes('multipart/form-data')
  @ApiBody({
    schema: {
      type: 'object',
      properties: { avatar: { type: 'string', format: 'binary' } },
    },
  })
  @ApiOperation({ summary: 'Upload avatar photo (max 5MB, JPEG/PNG/WebP)' })
  @ApiResponse({ status: 200, description: 'Avatar updated' })
  uploadAvatar(
    @CurrentUser() token: DecodedIdToken,
    @UploadedFile() file: Express.Multer.File,
  ) {
    return this.users.uploadAvatar(token.uid, file);
  }

  @Post('me/cedula')
  @UseGuards(FirebaseAuthGuard)
  @ApiBearerAuth()
  @HttpCode(HttpStatus.OK)
  @UseInterceptors(
    FileFieldsInterceptor(
      [
        { name: 'front', maxCount: 1 },
        { name: 'back', maxCount: 1 },
      ],
      {
        limits: { fileSize: 10 * 1024 * 1024 },
        fileFilter: IMAGE_FILTER,
      },
    ),
  )
  @ApiConsumes('multipart/form-data')
  @ApiBody({
    schema: {
      type: 'object',
      required: ['front', 'back'],
      properties: {
        front: { type: 'string', format: 'binary', description: 'Front of cedula' },
        back: { type: 'string', format: 'binary', description: 'Back of cedula' },
      },
    },
  })
  @ApiOperation({ summary: 'Upload cedula photos for identity verification (max 10MB each)' })
  @ApiResponse({ status: 200, description: 'Cedula uploaded, pending admin review' })
  uploadCedula(
    @CurrentUser() token: DecodedIdToken,
    @UploadedFiles()
    files: { front?: Express.Multer.File[]; back?: Express.Multer.File[] },
  ) {
    return this.users.uploadCedula(token.uid, files.front?.[0], files.back?.[0]);
  }

  @Get(':id')
  @ApiOperation({ summary: 'Get public profile of any user' })
  @ApiResponse({ status: 200, description: 'Public user profile' })
  @ApiResponse({ status: 404, description: 'User not found' })
  getPublicProfile(@Param('id', ParseUUIDPipe) id: string) {
    return this.users.getPublicProfile(id);
  }
}
