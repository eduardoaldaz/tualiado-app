import {
  Body,
  Controller,
  Get,
  HttpCode,
  HttpStatus,
  Param,
  ParseUUIDPipe,
  Patch,
  Query,
  UseGuards,
} from '@nestjs/common';
import {
  ApiBearerAuth,
  ApiOperation,
  ApiTags,
} from '@nestjs/swagger';
import { FirebaseAuthGuard } from '../auth/guards/firebase-auth.guard';
import { AdminService } from './admin.service';
import { ListUsersDto } from './dto/list-users.dto';
import { VerifyUserDto } from './dto/verify-user.dto';
import { AdminGuard } from './guards/admin.guard';

@ApiTags('admin')
@ApiBearerAuth()
@UseGuards(FirebaseAuthGuard, AdminGuard)
@Controller('admin')
export class AdminController {
  constructor(private admin: AdminService) {}

  @Get('stats')
  @ApiOperation({ summary: 'Platform statistics' })
  getStats() {
    return this.admin.getStats();
  }

  @Get('users')
  @ApiOperation({ summary: 'List all users with optional filters' })
  listUsers(@Query() dto: ListUsersDto) {
    return this.admin.listUsers(dto);
  }

  @Patch('users/:id/verify')
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Approve or reject cedula verification' })
  verifyUser(
    @Param('id', ParseUUIDPipe) id: string,
    @Body() dto: VerifyUserDto,
  ) {
    return this.admin.verifyUser(id, dto);
  }

  @Patch('users/:id/toggle-active')
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Enable or disable a user account' })
  toggleActive(@Param('id', ParseUUIDPipe) id: string) {
    return this.admin.toggleActive(id);
  }
}
