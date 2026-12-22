import { Pipe, PipeTransform } from '@angular/core';
import { formatMoney } from '../models/labels';

@Pipe({ name: 'money' })
export class MoneyPipe implements PipeTransform {
  transform(value: number | string | null | undefined, currency = 'MAD'): string {
    return formatMoney(value, currency);
  }
}
