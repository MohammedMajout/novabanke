import { Component, input } from '@angular/core';
import { MoneyPipe } from '../pipes/money.pipe';

@Component({
  selector: 'nb-money',
  imports: [MoneyPipe],
  template: `<span class="money">{{ value() | money: currency() }}</span>`,
})
export class Money {
  readonly value = input<number | string | null>(null);
  readonly currency = input('MAD');
}
