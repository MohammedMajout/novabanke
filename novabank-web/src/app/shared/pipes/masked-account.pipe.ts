import { Pipe, PipeTransform } from '@angular/core';
import { maskAccount } from '../models/labels';

@Pipe({ name: 'maskedAccount' })
export class MaskedAccountPipe implements PipeTransform {
  transform(value: string | null | undefined): string {
    return maskAccount(value);
  }
}
