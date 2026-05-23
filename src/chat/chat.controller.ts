import { Controller, Get, Param, ParseUUIDPipe, Query, UseGuards } from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiQuery, ApiTags } from '@nestjs/swagger';
import { DecodedIdToken } from 'firebase-admin/auth';
import { CurrentUser } from '../auth/decorators/current-user.decorator';
import { FirebaseAuthGuard } from '../auth/guards/firebase-auth.guard';
import { ChatService } from './chat.service';

@ApiTags('chat')
@ApiBearerAuth()
@UseGuards(FirebaseAuthGuard)
@Controller('chat')
export class ChatController {
  constructor(private chat: ChatService) {}

  @Get(':requestId/messages')
  @ApiOperation({ summary: 'Get message history for a request (participants only)' })
  @ApiQuery({ name: 'page', required: false, type: Number })
  @ApiQuery({ name: 'limit', required: false, type: Number })
  getMessages(
    @CurrentUser() t: DecodedIdToken,
    @Param('requestId', ParseUUIDPipe) requestId: string,
    @Query('page') page = 1,
    @Query('limit') limit = 50,
  ) {
    // Guard already verified token; we need DB userId via service
    // ChatService.getMessages will validate participation
    return this.chat.getMessages(requestId, t.uid, Number(page), Number(limit));
  }
}
