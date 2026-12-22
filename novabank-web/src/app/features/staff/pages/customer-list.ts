import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { Router } from '@angular/router';
import { Customer, KycStatus } from '../../../shared/models/api.models';
import { KYC_LABEL, formatDay } from '../../../shared/models/labels';
import { DataTable, TableColumn } from '../../../shared/ui/data-table';
import { PageHeader } from '../../../shared/ui/page-header';
import { CustomerApi } from '../../customer/data/customer.api';

@Component({
  selector: 'nb-customer-list',
  imports: [PageHeader, DataTable, ReactiveFormsModule, MatFormFieldModule, MatSelectModule],
  templateUrl: './customer-list.html',
})
export class CustomerListPage {
  private readonly api = inject(CustomerApi);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly rows = signal<Customer[]>([]);
  protected readonly total = signal(0);
  protected readonly page = signal(0);
  protected readonly size = signal(20);
  protected readonly loading = signal(true);
  protected readonly filter = this.formBuilder.nonNullable.control<KycStatus | ''>('');
  protected readonly columns: TableColumn<Customer>[] = [
    { key: 'name', header: 'Client', cell: (row) => `${row.firstName} ${row.lastName}` },
    { key: 'id', header: 'Pièce', cell: (row) => row.nationalId },
    { key: 'city', header: 'Ville', cell: (row) => row.address.city },
    { key: 'birth', header: 'Naissance', cell: (row) => formatDay(row.birthDate) },
    {
      key: 'kyc',
      header: 'KYC',
      cell: () => '',
      chip: (row) => ({
        label: KYC_LABEL[row.kycStatus],
        tone: row.kycStatus === 'APPROVED' ? 'ok' : row.kycStatus === 'REJECTED' ? 'bad' : 'wait',
      }),
    },
  ];

  constructor() {
    this.load();
    this.filter.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.page.set(0);
      this.load();
    });
  }

  protected changePage(event: { page: number; size: number }): void {
    this.page.set(event.page);
    this.size.set(event.size);
    this.load();
  }

  protected open(row: Customer): void {
    void this.router.navigate(['/staff/customers', row.id]);
  }

  private load(): void {
    this.loading.set(true);
    this.api
      .list(this.filter.value, this.page(), this.size())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (result) => {
          this.rows.set(result.content);
          this.total.set(result.totalElements);
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
  }
}
