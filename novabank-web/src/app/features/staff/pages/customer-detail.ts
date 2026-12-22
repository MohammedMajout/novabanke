import { Component, DestroyRef, effect, inject, input, signal, untracked } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { messageFrom } from '../../../core/messages/error-messages';
import { ToastService } from '../../../core/messages/toast.service';
import { Account, Customer } from '../../../shared/models/api.models';
import { ACCOUNT_TYPE_LABEL, KYC_LABEL, formatDay } from '../../../shared/models/labels';
import { confirm } from '../../../shared/ui/confirm-dialog';
import { Money } from '../../../shared/ui/money';
import { PageHeader } from '../../../shared/ui/page-header';
import { askReason } from '../../../shared/ui/reason-dialog';
import { StatusChip } from '../../../shared/ui/status-chip';
import { AccountApi } from '../../accounts/data/account.api';
import { CustomerApi } from '../../customer/data/customer.api';

@Component({
  selector: 'nb-customer-detail',
  imports: [PageHeader, StatusChip, Money, MatButtonModule, MatProgressSpinnerModule, RouterLink],
  templateUrl: './customer-detail.html',
})
export class CustomerDetailPage {
  readonly id = input.required<string>();
  private readonly customers = inject(CustomerApi);
  private readonly accountsApi = inject(AccountApi);
  private readonly auth = inject(AuthService);
  private readonly dialog = inject(MatDialog);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly customer = signal<Customer | null>(null);
  protected readonly accounts = signal<Account[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly canReview = this.auth.hasRole('ADVISOR');
  protected readonly typeLabel = ACCOUNT_TYPE_LABEL;
  protected readonly kycLabel = KYC_LABEL;
  protected readonly formatDay = formatDay;

  constructor() {
    effect(() => {
      const id = Number(this.id());
      if (!Number.isInteger(id) || id <= 0) return;
      untracked(() => this.load(id));
    });
  }

  protected tone(): 'ok' | 'wait' | 'bad' {
    const status = this.customer()?.kycStatus;
    if (status === 'APPROVED') return 'ok';
    if (status === 'REJECTED') return 'bad';
    return 'wait';
  }

  protected approve(): void {
    const customer = this.customer();
    if (!customer) return;
    confirm(this.dialog, {
      title: 'Valider le KYC',
      message: `Approuver le dossier de ${customer.firstName} ${customer.lastName} ?`,
      confirmLabel: 'Approuver',
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((accepted) => {
        if (!accepted) return;
        this.customers
          .approve(customer.id)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe({
            next: (updated) => {
              this.customer.set(updated);
              this.toast.success('Dossier approuvé.');
              this.loadAccounts(updated.id);
            },
            error: (err: unknown) => this.error.set(messageFrom(err)),
          });
      });
  }

  protected reject(): void {
    const customer = this.customer();
    if (!customer) return;
    askReason(this.dialog, 'Refuser le dossier KYC')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((reason) => {
        if (!reason) return;
        this.customers
          .reject(customer.id, reason)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe({
            next: (updated) => {
              this.customer.set(updated);
              this.toast.success('Dossier refusé.');
            },
            error: (err: unknown) => this.error.set(messageFrom(err)),
          });
      });
  }

  private load(id: number): void {
    this.loading.set(true);
    this.customers
      .get(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (customer) => {
          this.customer.set(customer);
          this.loading.set(false);
          this.loadAccounts(customer.id);
        },
        error: (err: unknown) => {
          this.loading.set(false);
          this.error.set(messageFrom(err));
        },
      });
  }

  private loadAccounts(customerId: number): void {
    this.accountsApi
      .byCustomer(customerId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((accounts) => this.accounts.set(accounts));
  }
}
