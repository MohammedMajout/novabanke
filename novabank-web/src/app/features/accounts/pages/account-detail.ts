import { DecimalPipe } from '@angular/common';
import { Component, DestroyRef, effect, inject, input, signal, untracked } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterLink } from '@angular/router';
import { messageFrom } from '../../../core/messages/error-messages';
import { Account } from '../../../shared/models/api.models';
import { ACCOUNT_STATUS_LABEL, ACCOUNT_TYPE_LABEL, formatRate, formatWhen } from '../../../shared/models/labels';
import { Money } from '../../../shared/ui/money';
import { PageHeader } from '../../../shared/ui/page-header';
import { StatusChip } from '../../../shared/ui/status-chip';
import { StatementPanel } from '../../statements/components/statement-panel';
import { MovementsTable } from '../components/movements-table';
import { AccountApi } from '../data/account.api';

@Component({
  selector: 'nb-account-detail',
  imports: [
    PageHeader,
    Money,
    StatusChip,
    MovementsTable,
    StatementPanel,
    RouterLink,
    MatButtonModule,
    MatProgressSpinnerModule,
    DecimalPipe,
  ],
  templateUrl: './account-detail.html',
})
export class AccountDetailPage {
  readonly id = input.required<string>();
  private readonly api = inject(AccountApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly account = signal<Account | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly typeLabel = ACCOUNT_TYPE_LABEL;
  protected readonly statusLabel = ACCOUNT_STATUS_LABEL;
  protected readonly formatWhen = formatWhen;
  protected readonly formatRate = formatRate;

  constructor() {
    effect(() => {
      const id = Number(this.id());
      if (!Number.isInteger(id) || id <= 0) return;
      untracked(() => this.load(id));
    });
  }

  protected tone(status: Account['status']): 'ok' | 'wait' | 'neutral' {
    if (status === 'ACTIVE') return 'ok';
    if (status === 'BLOCKED') return 'wait';
    return 'neutral';
  }

  private load(id: number): void {
    this.loading.set(true);
    this.api
      .get(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (account) => {
          this.account.set(account);
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.loading.set(false);
          this.error.set(messageFrom(err));
        },
      });
  }
}
