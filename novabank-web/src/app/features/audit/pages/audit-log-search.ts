import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { AuditLog } from '../../../shared/models/api.models';
import { AUDIT_OUTCOME_LABEL, formatWhen } from '../../../shared/models/labels';
import { DataTable, TableColumn } from '../../../shared/ui/data-table';
import { PageHeader } from '../../../shared/ui/page-header';
import { AuditApi } from '../data/audit.api';

@Component({
  selector: 'nb-audit-log',
  imports: [PageHeader, DataTable, ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  templateUrl: './audit-log-search.html',
})
export class AuditLogPage {
  private readonly api = inject(AuditApi);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly rows = signal<AuditLog[]>([]);
  protected readonly total = signal(0);
  protected readonly page = signal(0);
  protected readonly size = signal(20);
  protected readonly loading = signal(true);
  protected readonly selected = signal<AuditLog | null>(null);
  protected readonly formatWhen = formatWhen;
  protected readonly form = this.formBuilder.nonNullable.group({
    actor: [''],
    action: [''],
    outcome: ['' as '' | 'SUCCESS' | 'FAILURE'],
    from: [''],
    to: [''],
  });
  protected readonly columns: TableColumn<AuditLog>[] = [
    { key: 'date', header: 'Date', cell: (row) => formatWhen(row.occurredAt) },
    { key: 'actor', header: 'Acteur', cell: (row) => row.actor || '—' },
    { key: 'action', header: 'Action', cell: (row) => row.action },
    { key: 'target', header: 'Cible', cell: (row) => row.target || '—' },
    {
      key: 'outcome',
      header: 'Résultat',
      cell: () => '',
      chip: (row) => ({
        label: AUDIT_OUTCOME_LABEL[row.outcome],
        tone: row.outcome === 'SUCCESS' ? 'ok' : 'bad',
      }),
    },
  ];

  constructor() {
    this.search();
  }

  protected search(): void {
    this.page.set(0);
    this.fetch();
  }

  protected changePage(event: { page: number; size: number }): void {
    this.page.set(event.page);
    this.size.set(event.size);
    this.fetch();
  }

  protected choose(row: AuditLog): void {
    this.selected.set(row);
  }

  private fetch(): void {
    this.loading.set(true);
    this.api
      .search(this.form.getRawValue(), this.page(), this.size())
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
