import { Injectable, OnModuleInit } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { v2 as cloudinary } from 'cloudinary';
import * as streamifier from 'streamifier';

export interface CloudinaryResult {
  url: string;
  publicId: string;
}

@Injectable()
export class UploadService implements OnModuleInit {
  constructor(private config: ConfigService) {}

  onModuleInit() {
    cloudinary.config({
      cloud_name: this.config.get('CLOUDINARY_CLOUD_NAME'),
      api_key: this.config.get('CLOUDINARY_API_KEY'),
      api_secret: this.config.get('CLOUDINARY_API_SECRET'),
    });
  }

  uploadImage(
    buffer: Buffer,
    folder: string,
    options: Record<string, unknown> = {},
  ): Promise<CloudinaryResult> {
    return new Promise((resolve, reject) => {
      const stream = cloudinary.uploader.upload_stream(
        { folder: `tualiado/${folder}`, resource_type: 'image', ...options },
        (error, result) => {
          if (error || !result) {
            return reject(new Error(error?.message ?? 'Upload failed'));
          }
          resolve({ url: result.secure_url, publicId: result.public_id });
        },
      );
      streamifier.createReadStream(buffer).pipe(stream);
    });
  }

  deleteImage(publicId: string): Promise<void> {
    return cloudinary.uploader.destroy(publicId).then(() => undefined);
  }
}
