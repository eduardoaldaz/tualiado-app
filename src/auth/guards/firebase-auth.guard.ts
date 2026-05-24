import {
  CanActivate,
  ExecutionContext,
  Injectable,
  UnauthorizedException,
} from '@nestjs/common';
import { Request } from 'express';
import { FirebaseService } from '../firebase.service';

@Injectable()
export class FirebaseAuthGuard implements CanActivate {
  constructor(private firebase: FirebaseService) {}

  async canActivate(context: ExecutionContext): Promise<boolean> {
    const request = context.switchToHttp().getRequest<Request>();

    // Dev-only bypass: header X-Test-UID skips Firebase verification
    if (
      process.env.NODE_ENV === 'development' &&
      request.headers['x-test-uid']
    ) {
      const uid = request.headers['x-test-uid'] as string;
      (request as any).firebaseUser = {
        uid,
        phone_number: `+593${uid.slice(-9).padStart(9, '0')}`,
        email: null,
      };
      return true;
    }

    const authHeader = request.headers.authorization;
    if (!authHeader?.startsWith('Bearer ')) {
      throw new UnauthorizedException('Missing authorization token');
    }

    const token = authHeader.slice(7);

    try {
      const decoded = await this.firebase.verifyIdToken(token);
      (request as any).firebaseUser = decoded;
      return true;
    } catch {
      throw new UnauthorizedException('Invalid or expired token');
    }
  }
}
