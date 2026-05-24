import {
  Body,
  Controller,
  Delete,
  Get,
  HttpCode,
  HttpStatus,
  Param,
  ParseUUIDPipe,
  Patch,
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
  ApiResponse,
  ApiTags,
} from '@nestjs/swagger';
import { DecodedIdToken } from 'firebase-admin/auth';
import { CurrentUser } from '../auth/decorators/current-user.decorator';
import { FirebaseAuthGuard } from '../auth/guards/firebase-auth.guard';
import { AddCategoriesDto } from './dto/add-categories.dto';
import { CreateProfessionalProfileDto } from './dto/create-profile.dto';
import { ListProfessionalsDto } from './dto/list-professionals.dto';
import { UpdateAvailabilityDto } from './dto/update-availability.dto';
import { UpdateProfessionalProfileDto } from './dto/update-profile.dto';
import { ProfessionalsService } from './professionals.service';

const IMAGE_FILTER = (_req: any, file: Express.Multer.File, cb: Function) => {
  if (!/^image\/(jpeg|png|webp)$/.test(file.mimetype)) {
    return cb(new Error('Only JPEG, PNG and WebP images are allowed'), false);
  }
  cb(null, true);
};

@ApiTags('professionals')
@Controller('professionals')
export class ProfessionalsController {
  constructor(private pros: ProfessionalsService) {}

  // ── Public ────────────────────────────────────────────────────────────────

  @Get()
  @ApiOperation({ summary: 'List professionals with optional filters' })
  list(@Query() dto: ListProfessionalsDto) {
    return this.pros.list(dto);
  }

  @Get(':userId')
  @ApiOperation({ summary: 'Get professional profile by user ID' })
  @ApiResponse({ status: 404, description: 'Professional not found' })
  getByUserId(@Param('userId', ParseUUIDPipe) userId: string) {
    return this.pros.getByUserId(userId);
  }

  // ── My profile ────────────────────────────────────────────────────────────

  @Post('me')
  @UseGuards(FirebaseAuthGuard)
  @ApiBearerAuth()
  @ApiOperation({ summary: 'Create my professional profile (CLIENT → BOTH role)' })
  @ApiResponse({ status: 409, description: 'Profile already exists' })
  createMyProfile(
    @CurrentUser() token: DecodedIdToken,
    @Body() dto: CreateProfessionalProfileDto,
  ) {
    return this.pros.createMyProfile(token.uid, dto);
  }

  @Patch('me')
  @UseGuards(FirebaseAuthGuard)
  @ApiBearerAuth()
  @ApiOperation({ summary: 'Update my professional profile' })
  updateMyProfile(
    @CurrentUser() token: DecodedIdToken,
    @Body() dto: UpdateProfessionalProfileDto,
  ) {
    return this.pros.updateMyProfile(token.uid, dto);
  }

  @Patch('me/availability')
  @UseGuards(FirebaseAuthGuard)
  @ApiBearerAuth()
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Update my availability status (AVAILABLE / BUSY / OFFLINE)' })
  updateAvailability(
    @CurrentUser() token: DecodedIdToken,
    @Body() dto: UpdateAvailabilityDto,
  ) {
    return this.pros.updateAvailability(token.uid, dto);
  }

  // ── Categories ────────────────────────────────────────────────────────────

  @Post('me/categories')
  @UseGuards(FirebaseAuthGuard)
  @ApiBearerAuth()
  @ApiOperation({ summary: 'Add service categories to my profile' })
  addCategories(
    @CurrentUser() token: DecodedIdToken,
    @Body() dto: AddCategoriesDto,
  ) {
    return this.pros.addCategories(token.uid, dto);
  }

  @Delete('me/categories/:categoryId')
  @UseGuards(FirebaseAuthGuard)
  @ApiBearerAuth()
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Remove a service category from my profile' })
  removeCategory(
    @CurrentUser() token: DecodedIdToken,
    @Param('categoryId', ParseUUIDPipe) categoryId: string,
  ) {
    return this.pros.removeCategory(token.uid, categoryId);
  }

  // ── Portfolio ─────────────────────────────────────────────────────────────

  @Post('me/portfolio')
  @UseGuards(FirebaseAuthGuard)
  @ApiBearerAuth()
  @UseInterceptors(
    FileInterceptor('image', {
      limits: { fileSize: 5 * 1024 * 1024 },
      fileFilter: IMAGE_FILTER,
    }),
  )
  @ApiConsumes('multipart/form-data')
  @ApiBody({
    schema: {
      type: 'object',
      required: ['image'],
      properties: {
        image: { type: 'string', format: 'binary' },
        caption: { type: 'string', maxLength: 200 },
      },
    },
  })
  @ApiOperation({ summary: 'Upload a portfolio image (max 5MB, up to 20 images)' })
  addPortfolioImage(
    @CurrentUser() token: DecodedIdToken,
    @UploadedFile() file: Express.Multer.File,
    @Body('caption') caption?: string,
  ) {
    return this.pros.addPortfolioImage(token.uid, file, caption);
  }

  @Delete('me/portfolio/:imageId')
  @UseGuards(FirebaseAuthGuard)
  @ApiBearerAuth()
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Delete a portfolio image' })
  removePortfolioImage(
    @CurrentUser() token: DecodedIdToken,
    @Param('imageId', ParseUUIDPipe) imageId: string,
  ) {
    return this.pros.removePortfolioImage(token.uid, imageId);
  }
}
