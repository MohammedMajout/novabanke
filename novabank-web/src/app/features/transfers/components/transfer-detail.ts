import { Component, input } from '@angular/core';
import { Transfer } from '../../../shared/models/api.models';
import { formatMoney, formatWhen, transferLabel } from '../../../shared/models/labels';
import { StatusChip } from '../../../shared/ui/status-chip';

@Component({
  selector: 'nb-transfer-detail',
  imports: [StatusChip],
  template: `
    @if (transfer(); as item) {
      <article class="panel">
        <header class="split">
          <div>
            <p class="eyebrow">{{ item.reference }}</p>
            <h2>{{ formatMoney(item.amount, item.currency) }}</h2>
          </div>
          <nb-status-chip [label]="label()" [tone]="tone()" />
        </header>
        <div class="facts">
          <div class="fact"><span>Depuis</span>{{ item.fromAccountNumber }}</div>
          <div class="fact"><span>Vers</span>{{ item.toAccountNumber }}</div>
          <div class="fact"><span>Créé</span>{{ formatWhen(item.createdAt) }}</div>
          <div class="fact"><span>Exécuté</span>{{ formatWhen(item.executedAt) }}</div>
        </div>
        @if (item.label) {
          <p>{{ item.label }}</p>
        }
        @if (audience() === 'client' && item.status === 'PENDING_REVIEW') {
          <p class="note">Votre virement est en cours de traitement.</p>
        }
        @if (audience() === 'staff' && item.reviewReason) {
          <p class="note">Motif de revue : {{ item.reviewReason }}</p>
        }
        @if (item.rejectionReason) {
          <p class="alert" role="status">Refus : {{ item.rejectionReason }}</p>
        }
        @if (item.reviewedBy) {
          <p class="meta">Décision de {{ item.reviewedBy }} le {{ formatWhen(item.reviewedAt) }}</p>
        }
      </article>
    }
  `,
})
export class TransferDetail {
  readonly transfer = input.required<Transfer>();
  readonly audience = input<'client' | 'staff'>('client');
  protected readonly formatMoney = formatMoney;
  protected readonly formatWhen = formatWhen;

  protected label(): string {
    return transferLabel(this.transfer().status, this.audience());
  }

  protected tone(): 'ok' | 'wait' | 'bad' {
    const status = this.transfer().status;
    if (status === 'COMPLETED') return 'ok';
    if (status === 'REJECTED') return 'bad';
    return 'wait';
  }
}
