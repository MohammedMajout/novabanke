import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, ValidatorFn, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { RouterLink } from '@angular/router';
import { messageFrom, problemOf } from '../../../core/messages/error-messages';
import { ToastService } from '../../../core/messages/toast.service';
import { applyServerErrors, fieldError } from '../../../shared/forms/form-errors';
import { accountNumberValidator, amountValidator, parseAmount } from '../../../shared/forms/validators';
import { Account } from '../../../shared/models/api.models';
import { formatMoney } from '../../../shared/models/labels';
import { confirm } from '../../../shared/ui/confirm-dialog';
import { PageHeader } from '../../../shared/ui/page-header';
import { AccountApi } from '../../accounts/data/account.api';
import { TransferApi } from '../data/transfer.api';

const differentAccounts: ValidatorFn = (group) => {
  const from = group.get('fromAccountNumber')?.value;
  const to = group.get('toAccountNumber')?.value;
  if (!from || !to || from !== to) return null;
  return { sameAccount: true };
};

@Component({
  selector: 'nb-transfer-form',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, PageHeader, RouterLink],
  templateUrl: './transfer-form.html',
})
export class TransferFormPage {
  private readonly accountsApi = inject(AccountApi);
  private readonly transfers = inject(TransferApi);
  private readonly dialog = inject(MatDialog);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  private idempotencyKey = crypto.randomUUID();
  protected readonly accounts = signal<Account[]>([]);
  protected readonly submitting = signal(false);
  protected readonly error = signal('');
  protected readonly form = this.formBuilder.nonNullable.group(
    {
      fromAccountNumber: ['', Validators.required],
      toAccountNumber: ['', [Validators.required, accountNumberValidator]],
      amount: ['', [Validators.required, amountValidator]],
      label: ['', Validators.maxLength(100)],
    },
    { validators: differentAccounts },
  );

  constructor() {
    this.accountsApi
      .mine()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((accounts) => {
        const active = accounts.filter((account) => account.status === 'ACTIVE');
        this.accounts.set(active);
        if (active[0]) this.form.controls.fromAccountNumber.setValue(active[0].accountNumber);
      });
  }

  protected invalid(name: 'fromAccountNumber' | 'toAccountNumber' | 'amount' | 'label'): string | null {
    if (name === 'toAccountNumber' && this.form.hasError('sameAccount') && this.form.controls.toAccountNumber.touched) {
      return 'Les comptes source et destinataire sont identiques';
    }
    return fieldError(this.form.controls[name]);
  }

  protected submit(): void {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const amount = parseAmount(raw.amount);
    confirm(this.dialog, {
      title: 'Confirmer le virement',
      message: `Envoyer ${formatMoney(amount)} depuis ${raw.fromAccountNumber} vers ${raw.toAccountNumber} ?`,
      confirmLabel: 'Virer',
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((accepted) => {
        if (accepted) this.send(amount);
      });
  }

  private send(amount: number): void {
    const raw = this.form.getRawValue();
    this.submitting.set(true);
    this.error.set('');
    this.transfers
      .create(
        {
          fromAccountNumber: raw.fromAccountNumber,
          toAccountNumber: raw.toAccountNumber.toUpperCase(),
          amount,
          label: raw.label.trim() ? raw.label.trim() : null,
        },
        this.idempotencyKey,
      )
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (transfer) => {
          this.submitting.set(false);
          this.idempotencyKey = crypto.randomUUID();
          this.form.controls.amount.reset('');
          this.form.controls.label.reset('');
          this.form.controls.toAccountNumber.reset('');
          this.toast.success(
            transfer.status === 'PENDING_REVIEW'
              ? 'Virement enregistré. Il est en cours de traitement.'
              : 'Virement exécuté.',
          );
        },
        error: (err: unknown) => {
          this.submitting.set(false);
          applyServerErrors(this.form, problemOf(err));
          this.error.set(messageFrom(err));
        },
      });
  }
}
