import { DecimalPipe } from '@angular/common';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterLink } from '@angular/router';
import { messageFrom } from '../../../core/messages/error-messages';
import { ToastService } from '../../../core/messages/toast.service';
import { Account, Customer } from '../../../shared/models/api.models';
import { ACCOUNT_STATUS_LABEL, ACCOUNT_TYPE_LABEL, maskAccount } from '../../../shared/models/labels';
import { EmptyState } from '../../../shared/ui/empty-state';
import { Money } from '../../../shared/ui/money';
import { PageHeader } from '../../../shared/ui/page-header';
import { StatusChip } from '../../../shared/ui/status-chip';
import { CustomerApi } from '../../customer/data/customer.api';
import { OpenAccountDialog } from '../components/open-account';
import { AccountApi } from '../data/account.api';

@Component({
  selector: 'nb-account-list',
  imports: [PageHeader, Money, StatusChip, EmptyState, RouterLink, MatButtonModule, MatProgressSpinnerModule, DecimalPipe],
  templateUrl: './account-list.html',
})
export class AccountListPage {
  private readonly api = inject(AccountApi);
  private readonly customers = inject(CustomerApi);
  private readonly dialog = inject(MatDialog);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly accounts = signal<Account[]>([]);
  protected readonly customer = signal<Customer | null>(null);
  protected readonly typeLabel = ACCOUNT_TYPE_LABEL;
  protected readonly statusLabel = ACCOUNT_STATUS_LABEL;
  protected readonly maskAccount = maskAccount;

  constructor() {
    this.reload();
    this.customers
      .me()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (customer) => this.customer.set(customer),
        error: () => undefined,
      });
  }

  protected tone(status: Account['status']): 'ok' | 'wait' | 'neutral' {
    if (status === 'ACTIVE') return 'ok';
    if (status === 'BLOCKED') return 'wait';
    return 'neutral';
  }

  protected open(): void {
    this.dialog
      .open<OpenAccountDialog, void, Account['type']>(OpenAccountDialog, { width: '420px' })
      .afterClosed()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((type) => {
        if (!type) return;
        this.api
          .open(type)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe({
            next: () => {
              this.toast.success('Compte ouvert.');
              this.reload();
            },
            error: (err: unknown) => this.error.set(messageFrom(err)),
          });
      });
  }

  private reload(): void {
    this.loading.set(true);
    this.api
      .mine()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (accounts) => {
          this.accounts.set(accounts);
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.loading.set(false);
          this.error.set(messageFrom(err));
        },
      });
  }
}
