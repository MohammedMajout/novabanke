import { Component, DestroyRef, effect, inject, input, signal, untracked } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Movement } from '../../../shared/models/api.models';
import { MOVEMENT_LABEL, formatMoney, formatWhen } from '../../../shared/models/labels';
import { DataTable, TableColumn } from '../../../shared/ui/data-table';
import { AccountApi } from '../data/account.api';

@Component({
  selector: 'nb-movements-table',
  imports: [DataTable],
  template: `
    <nb-data-table
      [columns]="columns"
      [rows]="rows()"
      [loading]="loading()"
      [page]="page()"
      [size]="size()"
      [total]="total()"
      emptyTitle="Aucun mouvement"
      (pageChange)="changePage($event)"
    />
  `,
})
export class MovementsTable {
  readonly accountId = input.required<number>();
  private readonly api = inject(AccountApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly rows = signal<Movement[]>([]);
  protected readonly total = signal(0);
  protected readonly page = signal(0);
  protected readonly size = signal(20);
  protected readonly loading = signal(true);
  protected readonly columns: TableColumn<Movement>[] = [
    { key: 'date', header: 'Date', cell: (row) => formatWhen(row.createdAt) },
    { key: 'type', header: 'Type', cell: (row) => MOVEMENT_LABEL[row.type] },
    { key: 'label', header: 'Libellé', cell: (row) => row.label || '—' },
    { key: 'reference', header: 'Référence', cell: (row) => row.reference || '—' },
    { key: 'amount', header: 'Montant', align: 'end', cell: (row) => formatMoney(row.amount) },
    { key: 'after', header: 'Solde après', align: 'end', cell: (row) => formatMoney(row.balanceAfter) },
  ];

  constructor() {
    let previousId = 0;
    effect(() => {
      const id = this.accountId();
      const page = this.page();
      const size = this.size();
      untracked(() => {
        if (id !== previousId) {
          previousId = id;
          if (page !== 0) {
            this.page.set(0);
            return;
          }
        }
        this.fetch(id, page, size);
      });
    });
  }

  protected changePage(event: { page: number; size: number }): void {
    this.page.set(event.page);
    this.size.set(event.size);
  }

  private fetch(id: number, page: number, size: number): void {
    this.loading.set(true);
    this.api
      .movements(id, page, size)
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
