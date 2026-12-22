import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { messageFrom, problemOf } from '../../../core/messages/error-messages';
import { ToastService } from '../../../core/messages/toast.service';
import { applyServerErrors, fieldError } from '../../../shared/forms/form-errors';
import { adultValidator, cinValidator, phoneValidator } from '../../../shared/forms/validators';
import { Customer } from '../../../shared/models/api.models';
import { KYC_LABEL, formatDay } from '../../../shared/models/labels';
import { PageHeader } from '../../../shared/ui/page-header';
import { StatusChip } from '../../../shared/ui/status-chip';
import { CustomerApi } from '../data/customer.api';

@Component({
  selector: 'nb-profile',
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    PageHeader,
    StatusChip,
  ],
  templateUrl: './profile.html',
})
export class ProfilePage {
  private readonly api = inject(CustomerApi);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly customer = signal<Customer | null>(null);
  protected readonly formatDay = formatDay;
  protected readonly kycLabel = KYC_LABEL;
  protected readonly form = this.formBuilder.nonNullable.group({
    firstName: ['', [Validators.required, Validators.maxLength(80)]],
    lastName: ['', [Validators.required, Validators.maxLength(80)]],
    birthDate: ['', [Validators.required, adultValidator]],
    nationalId: ['', [Validators.required, cinValidator]],
    phone: ['', [Validators.required, phoneValidator]],
    address: this.formBuilder.nonNullable.group({
      addressLine: ['', [Validators.required, Validators.maxLength(200)]],
      city: ['', [Validators.required, Validators.maxLength(80)]],
      postalCode: ['', Validators.maxLength(20)],
      country: ['Maroc', [Validators.required, Validators.maxLength(60)]],
    }),
  });

  constructor() {
    this.api
      .me()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (customer) => this.show(customer),
        error: (err: unknown) => {
          this.loading.set(false);
          if (err instanceof HttpErrorResponse && err.status === 404) return;
          this.error.set(messageFrom(err));
        },
      });
  }

  protected invalid(path: string): string | null {
    return fieldError(this.form.get(path));
  }

  protected tone(): 'ok' | 'wait' | 'bad' {
    const status = this.customer()?.kycStatus;
    if (status === 'APPROVED') return 'ok';
    if (status === 'REJECTED') return 'bad';
    return 'wait';
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.error.set('');
    const raw = this.form.getRawValue();
    const request = this.customer()
      ? this.api.update({ phone: raw.phone, address: raw.address })
      : this.api.create(raw);
    request.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (customer) => {
        this.saving.set(false);
        if (this.customer()) {
          this.show(customer);
          this.toast.success('Profil mis à jour.');
          return;
        }
        this.auth
          .refreshOnce()
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe({
            next: () => {
              this.toast.success('Profil enregistré.');
              void this.router.navigate(['/app/dashboard']);
            },
            error: () => {
              this.show(customer);
              this.error.set('Profil créé. Reconnectez-vous pour obtenir un jeton à jour.');
            },
          });
      },
      error: (err: unknown) => {
        this.saving.set(false);
        applyServerErrors(this.form, problemOf(err));
        this.error.set(messageFrom(err));
      },
    });
  }

  private show(customer: Customer): void {
    this.customer.set(customer);
    this.form.patchValue({
      firstName: customer.firstName,
      lastName: customer.lastName,
      birthDate: customer.birthDate,
      nationalId: customer.nationalId,
      phone: customer.phone,
      address: {
        addressLine: customer.address.addressLine,
        city: customer.address.city,
        postalCode: customer.address.postalCode ?? '',
        country: customer.address.country,
      },
    });
    this.form.controls.firstName.disable();
    this.form.controls.lastName.disable();
    this.form.controls.birthDate.disable();
    this.form.controls.nationalId.disable();
    this.loading.set(false);
  }
}
