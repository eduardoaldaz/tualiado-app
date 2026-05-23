import { IsNotEmpty, IsString, IsUUID, MaxLength } from 'class-validator';

export class SendMessageDto {
  @IsUUID('4')
  requestId: string;

  @IsString()
  @IsNotEmpty()
  @MaxLength(2000)
  content: string;
}
