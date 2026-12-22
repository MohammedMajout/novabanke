import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError, map, switchMap } from 'rxjs/operators';
import { messageFrom } from '../../../core/messages/error-messages';
import { Account, Customer, Movement } from '../../../shared/models/api.models';
import {
  ACCOUNT_TYPE_LABEL,
  KYC_LABEL,
  MOVEMENT_LABEL,
  formatMoney,
  formatWhen,
  maskAccount,
} from '../../../shared/models/labels';
import { EmptyState } from '../../../shared/ui/empty-state';
import { Money } from '../../../shared/ui/money';
import { PageHeader } from '../../../shared/ui/page-header';
import { StatusChip } from '../../../shared/ui/status-chip';
import { CustomerApi } from '../../customer/data/customer.api';
import { AccountApi } from '../data/account.api';

interface RecentMovement extends Movement {
  accountNumber: string;
}

@Component({
  selector: 'nb-dashboard',
  imports: [PageHeader, Money, StatusChip, EmptyState, RouterLink, MatButtonModule, MatIconModule, MatProgressSpinnerModule],
  templateUrl: './dashboard.html',
})
export class DashboardPage {
  private readonly accountsApi = inject(AccountApi);
  private readonly customers = inject(CustomerApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly customer = signal<Customer | null>(null);
  protected readonly accounts = signal<Account[]>([]);
  protected readonly recent = signal<RecentMovement[]>([]);
  protected readonly typeLabel = ACCOUNT_TYPE_LABEL;
  protected readonly kycLabel = KYC_LABEL;
  protected readonly movementLabel = MOVEMENT_LABEL;
  protected readonly maskAccount = maskAccount;
  protected readonly formatWhen = formatWhen;
  protected readonly formatMoney = formatMoney;

  constructor() {
    this.customers
      .me()
      .pipe(
        switchMap((customer) =>
          this.accountsApi.mine().pipe(map((accounts) => ({ customer, accounts }))),
        ),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: ({ customer, accounts }) => {
          this.customer.set(customer);
          this.accounts.set(accounts);
          this.loadRecent(accounts);
        },
        error: (err: unknown) => {
          this.loading.set(false);
          this.error.set(messageFrom(err));
        },
      });
  }

  protected kycTone(): 'ok' | 'wait' | 'bad' {
    const status = this.customer()?.kycStatus;
    if (status === 'APPROVED') return 'ok';
    if (status === 'REJECTED') return 'bad';
    return 'wait';
  }

  private loadRecent(accounts: Account[]): void {
    if (accounts.length === 0) {
      this.loading.set(false);
      return;
    }
    forkJoin(
      accounts.slice(0, 4).map((account) =>
        this.accountsApi.movements(account.id, 0, 5).pipe(
          map((page) => page.content.map((movement) => ({ ...movement, accountNumber: account.accountNumber }))),
          catchError(() => of([] as RecentMovement[])),
        ),
      ),
    )
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((groups) => {
        this.recent.set(
          groups
            .flat()
            .sort((a, b) => b.createdAt.localeCompare(a.createdAt))
            .slice(0, 8),
        );
        this.loading.set(false);
      });
  }
}
