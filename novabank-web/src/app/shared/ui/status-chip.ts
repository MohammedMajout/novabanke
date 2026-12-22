import { Component, input } from '@angular/core';

export type ChipTone = 'ok' | 'wait' | 'bad' | 'neutral' | 'info';

@Component({
  selector: 'nb-status-chip',
  template: `<span class="chip" [class]="'chip tone-' + tone()">{{ label() }}</span>`,
})
export class StatusChip {
  readonly label = input.required<string>();
  readonly tone = input<ChipTone>('neutral');
}
