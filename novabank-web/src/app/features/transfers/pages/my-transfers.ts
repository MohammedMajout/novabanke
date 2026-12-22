import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { RouterLink } from '@angular/router';
import { Transfer } from '../../../shared/models/api.models';
import { formatMoney, formatWhen, transferLabel } from '../../../shared/models/labels';
import { DataTable, TableColumn } from '../../../shared/ui/data-table';
import { PageHeader } from '../../../shared/ui/page-header';
import { TransferDetail } from '../components/transfer-detail';
import { TransferApi } from '../data/transfer.api';

@Component({
  selector: 'nb-my-transfers',
  imports: [PageHeader, DataTable, TransferDetail, RouterLink, MatButtonModule],
  templateUrl: './my-transfers.html',
})
export class MyTransfersPage {
  private readonly api = inject(TransferApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly rows = signal<Transfer[]>([]);
  protected readonly total = signal(0);
  protected readonly page = signal(0);
  protected readonly size = signal(20);
  protected readonly loading = signal(true);
  protected readonly selected = signal<Transfer | null>(null);
  protected readonly columns: TableColumn<Transfer>[] = [
    { key: 'date', header: 'Date', cell: (row) => formatWhen(row.createdAt) },
    { key: 'reference', header: 'Référence', cell: (row) => row.reference },
    { key: 'to', header: 'Destinataire', cell: (row) => row.toAccountNumber },
    { key: 'amount', header: 'Montant', align: 'end', cell: (row) => formatMoney(row.amount, row.currency) },
    {
      key: 'status',
      header: 'État',
      cell: () => '',
      chip: (row) => ({
        label: transferLabel(row.status, 'client'),
        tone: row.status === 'COMPLETED' ? 'ok' : row.status === 'REJECTED' ? 'bad' : 'wait',
      }),
    },
  ];

  constructor() {
    this.load();
  }

  protected changePage(event: { page: number; size: number }): void {
    this.page.set(event.page);
    this.size.set(event.size);
    this.load();
  }

  protected choose(row: Transfer): void {
    this.selected.set(row);
  }

  private load(): void {
    this.loading.set(true);
    this.api
      .mine(this.page(), this.size())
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
