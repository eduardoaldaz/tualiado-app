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
  Query,
  UseGuards,
} from '@nestjs/common';
import {
  ApiBearerAuth,
  ApiOperation,
  ApiResponse,
  ApiTags,
} from '@nestjs/swagger';
import { DecodedIdToken } from 'firebase-admin/auth';
import { CurrentUser } from '../auth/decorators/current-user.decorator';
import { FirebaseAuthGuard } from '../auth/guards/firebase-auth.guard';
import { CancelRequestDto } from './dto/cancel-request.dto';
import { CreateRequestDto } from './dto/create-request.dto';
import { ListRequestsDto } from './dto/list-requests.dto';
import { RequestsService } from './requests.service';

@ApiTags('requests')
@ApiBearerAuth()
@UseGuards(FirebaseAuthGuard)
@Controller('requests')
export class RequestsController {
  constructor(private reqs: RequestsService) {}

  @Post()
  @ApiOperation({ summary: 'Create a new service request (client)' })
  create(@CurrentUser() t: DecodedIdToken, @Body() dto: CreateRequestDto) {
    return this.reqs.create(t.uid, dto);
  }

  @Get('my')
  @ApiOperation({ summary: 'My requests as client' })
  listMine(@CurrentUser() t: DecodedIdToken, @Query() dto: ListRequestsDto) {
    return this.reqs.listMine(t.uid, dto);
  }

  @Get('received')
  @ApiOperation({ summary: 'Requests assigned to me as professional' })
  listReceived(@CurrentUser() t: DecodedIdToken, @Query() dto: ListRequestsDto) {
    return this.reqs.listReceived(t.uid, dto);
  }

  @Get('available')
  @ApiOperation({ summary: 'Pending requests available in my coverage area (professional)' })
  listAvailable(@CurrentUser() t: DecodedIdToken, @Query() dto: ListRequestsDto) {
    return this.reqs.listAvailable(t.uid, dto);
  }

  @Get(':id')
  @ApiOperation({ summary: 'Get request details (participants only)' })
  @ApiResponse({ status: 403, description: 'Not a participant' })
  getById(
    @CurrentUser() t: DecodedIdToken,
    @Param('id', ParseUUIDPipe) id: string,
  ) {
    return this.reqs.getById(t.uid, id);
  }

  @Patch(':id/accept')
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Accept a pending request (professional)' })
  accept(@CurrentUser() t: DecodedIdToken, @Param('id', ParseUUIDPipe) id: string) {
    return this.reqs.accept(t.uid, id);
  }

  @Patch(':id/start')
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Mark request as in-progress (assigned professional)' })
  start(@CurrentUser() t: DecodedIdToken, @Param('id', ParseUUIDPipe) id: string) {
    return this.reqs.start(t.uid, id);
  }

  @Patch(':id/complete')
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Mark request as completed (assigned professional)' })
  complete(@CurrentUser() t: DecodedIdToken, @Param('id', ParseUUIDPipe) id: string) {
    return this.reqs.complete(t.uid, id);
  }

  @Patch(':id/cancel')
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Cancel request (client: PENDING/ACCEPTED, professional: ACCEPTED/IN_PROGRESS)' })
  cancel(
    @CurrentUser() t: DecodedIdToken,
    @Param('id', ParseUUIDPipe) id: string,
    @Body() dto: CancelRequestDto,
  ) {
    return this.reqs.cancel(t.uid, id, dto);
  }
}
