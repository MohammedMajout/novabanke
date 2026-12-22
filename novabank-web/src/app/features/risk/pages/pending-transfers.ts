import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { AuthService } from '../../../core/auth/auth.service';
import { messageFrom } from '../../../core/messages/error-messages';
import { ToastService } from '../../../core/messages/toast.service';
import { Transfer, TransferStatus } from '../../../shared/models/api.models';
import { formatMoney, formatWhen, transferLabel } from '../../../shared/models/labels';
import { confirm } from '../../../shared/ui/confirm-dialog';
import { DataTable, TableColumn } from '../../../shared/ui/data-table';
import { PageHeader } from '../../../shared/ui/page-header';
import { askReason } from '../../../shared/ui/reason-dialog';
import { TransferDetail } from '../../transfers/components/transfer-detail';
import { TransferApi } from '../../transfers/data/transfer.api';

@Component({
  selector: 'nb-pending-transfers',
  imports: [PageHeader, DataTable, TransferDetail, ReactiveFormsModule, MatFormFieldModule, MatSelectModule, MatButtonModule],
  templateUrl: './pending-transfers.html',
})
export class PendingTransfersPage {
  private readonly api = inject(TransferApi);
  private readonly auth = inject(AuthService);
  private readonly dialog = inject(MatDialog);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly canReview = this.auth.hasRole('RISK_ANALYST');
  protected readonly rows = signal<Transfer[]>([]);
  protected readonly total = signal(0);
  protected readonly page = signal(0);
  protected readonly size = signal(20);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected readonly selected = signal<Transfer | null>(null);
  protected readonly filter = this.formBuilder.nonNullable.control<TransferStatus | ''>('PENDING_REVIEW');
  protected readonly columns: TableColumn<Transfer>[] = [
    { key: 'date', header: 'Date', cell: (row) => formatWhen(row.createdAt) },
    { key: 'reference', header: 'Référence', cell: (row) => row.reference },
    { key: 'from', header: 'Source', cell: (row) => row.fromAccountNumber },
    { key: 'to', header: 'Destinataire', cell: (row) => row.toAccountNumber },
    { key: 'amount', header: 'Montant', align: 'end', cell: (row) => formatMoney(row.amount, row.currency) },
    {
      key: 'status',
      header: 'État',
      cell: () => '',
      chip: (row) => ({
        label: transferLabel(row.status, 'staff'),
        tone: row.status === 'COMPLETED' ? 'ok' : row.status === 'REJECTED' ? 'bad' : 'wait',
      }),
    },
  ];

  constructor() {
    this.load();
    this.filter.valueChanges.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.page.set(0);
      this.selected.set(null);
      this.load();
    });
  }

  protected changePage(event: { page: number; size: number }): void {
    this.page.set(event.page);
    this.size.set(event.size);
    this.load();
  }

  protected choose(row: Transfer): void {
    this.api
      .get(row.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((transfer) => this.selected.set(transfer));
  }

  protected approve(): void {
    const transfer = this.selected();
    if (!transfer) return;
    confirm(this.dialog, {
      title: 'Approuver le virement',
      message: `Exécuter ${transfer.reference} ?`,
      confirmLabel: 'Approuver',
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((accepted) => {
        if (!accepted) return;
        this.api
          .approve(transfer.id)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe({
            next: (updated) => {
              this.selected.set(updated);
              this.toast.success('Virement approuvé.');
              this.load();
            },
            error: (err: unknown) => this.error.set(messageFrom(err)),
          });
      });
  }

  protected reject(): void {
    const transfer = this.selected();
    if (!transfer) return;
    askReason(this.dialog, 'Refuser le virement')
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((reason) => {
        if (!reason) return;
        this.api
          .reject(transfer.id, reason)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe({
            next: (updated) => {
              this.selected.set(updated);
              this.toast.success('Virement refusé.');
              this.load();
            },
            error: (err: unknown) => this.error.set(messageFrom(err)),
          });
      });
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
