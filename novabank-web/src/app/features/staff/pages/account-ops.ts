import { DecimalPipe } from '@angular/common';
import { Component, DestroyRef, effect, inject, input, signal, untracked } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { messageFrom, problemOf } from '../../../core/messages/error-messages';
import { ToastService } from '../../../core/messages/toast.service';
import { applyServerErrors, fieldError } from '../../../shared/forms/form-errors';
import { amountValidator, parseAmount } from '../../../shared/forms/validators';
import { Account } from '../../../shared/models/api.models';
import { ACCOUNT_STATUS_LABEL, ACCOUNT_TYPE_LABEL } from '../../../shared/models/labels';
import { confirm } from '../../../shared/ui/confirm-dialog';
import { Money } from '../../../shared/ui/money';
import { PageHeader } from '../../../shared/ui/page-header';
import { StatusChip } from '../../../shared/ui/status-chip';
import { MovementsTable } from '../../accounts/components/movements-table';
import { AccountApi } from '../../accounts/data/account.api';

@Component({
  selector: 'nb-account-ops',
  imports: [
    PageHeader,
    Money,
    StatusChip,
    MovementsTable,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    DecimalPipe,
  ],
  templateUrl: './account-ops.html',
})
export class AccountOpsPage {
  readonly id = input.required<string>();
  private readonly api = inject(AccountApi);
  private readonly dialog = inject(MatDialog);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly account = signal<Account | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly typeLabel = ACCOUNT_TYPE_LABEL;
  protected readonly statusLabel = ACCOUNT_STATUS_LABEL;
  protected readonly form = this.formBuilder.nonNullable.group({
    amount: ['', [Validators.required, amountValidator]],
    label: ['', Validators.maxLength(200)],
  });

  constructor() {
    effect(() => {
      const id = Number(this.id());
      if (!Number.isInteger(id) || id <= 0) return;
      untracked(() => this.load(id));
    });
  }

  protected invalid(): string | null {
    return fieldError(this.form.controls.amount) ?? fieldError(this.form.controls.label);
  }

  protected operate(kind: 'deposit' | 'withdraw'): void {
    const account = this.account();
    if (!account || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const amount = parseAmount(this.form.controls.amount.value);
    const label = this.form.controls.label.value.trim();
    const request =
      kind === 'deposit'
        ? this.api.deposit(account.id, amount, label)
        : this.api.withdraw(account.id, amount, label);
    request.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (updated) => {
        this.account.set(updated);
        this.form.reset({ amount: '', label: '' });
        this.toast.success(kind === 'deposit' ? 'Dépôt enregistré.' : 'Retrait enregistré.');
      },
      error: (err: unknown) => {
        applyServerErrors(this.form, problemOf(err));
        this.error.set(messageFrom(err));
      },
    });
  }

  protected block(): void {
    this.mutate('Bloquer le compte', 'Le client ne pourra plus débiter ce compte.', 'block');
  }

  protected unblock(): void {
    this.mutate('Débloquer le compte', 'Le compte redevient actif.', 'unblock');
  }

  protected close(): void {
    this.mutate('Clôturer le compte', 'Le solde doit être à zéro. Cette action est définitive.', 'close', true);
  }

  private mutate(title: string, message: string, action: 'block' | 'unblock' | 'close', danger = false): void {
    const account = this.account();
    if (!account) return;
    confirm(this.dialog, { title, message, confirmLabel: 'Confirmer', danger })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((accepted) => {
        if (!accepted) return;
        const request =
          action === 'block'
            ? this.api.block(account.id)
            : action === 'unblock'
              ? this.api.unblock(account.id)
              : this.api.close(account.id);
        request.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
          next: (updated) => {
            this.account.set(updated);
            this.error.set('');
            this.toast.success('Compte mis à jour.');
          },
          error: (err: unknown) => this.error.set(messageFrom(err)),
        });
      });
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
