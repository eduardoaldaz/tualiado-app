import {
  CanActivate,
  ExecutionContext,
  ForbiddenException,
  Injectable,
} from '@nestjs/common';
import { PrismaService } from '../../common/prisma.service';

@Injectable()
export class AdminGuard implements CanActivate {
  constructor(private prisma: PrismaService) {}

  async canActivate(context: ExecutionContext): Promise<boolean> {
    const request = context.switchToHttp().getRequest();
    // FirebaseAuthGuard must run first and attach firebaseUser
    const firebaseUid = request.firebaseUser?.uid;
    if (!firebaseUid) throw new ForbiddenException('Unauthorized');

    const user = await this.prisma.user.findUnique({ where: { firebaseUid } });
    if (!user || user.role !== 'ADMIN') {
      throw new ForbiddenException('Admin access required');
    }
    return true;
  }
}
