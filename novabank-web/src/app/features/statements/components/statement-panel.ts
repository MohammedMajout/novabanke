import { Component, DestroyRef, effect, inject, input, signal, untracked } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { Statement } from '../../../shared/models/api.models';
import { formatMoney, formatPeriod, formatWhen } from '../../../shared/models/labels';
import { EmptyState } from '../../../shared/ui/empty-state';
import { StatementApi } from '../data/statement.api';

@Component({
  selector: 'nb-statement-panel',
  imports: [MatButtonModule, MatProgressSpinnerModule, EmptyState],
  templateUrl: './statement-panel.html',
})
export class StatementPanel {
  readonly accountId = input.required<number>();
  private readonly api = inject(StatementApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly statements = signal<Statement[]>([]);
  protected readonly selected = signal<Statement | null>(null);
  protected readonly loading = signal(true);
  protected readonly formatPeriod = formatPeriod;
  protected readonly formatMoney = formatMoney;
  protected readonly formatWhen = formatWhen;

  constructor() {
    effect(() => {
      const id = this.accountId();
      untracked(() => this.load(id));
    });
  }

  protected open(statement: Statement): void {
    this.api
      .get(statement.accountId, statement.year, statement.month)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((detail) => this.selected.set(detail));
  }

  protected share(part: number, other: number): number {
    const total = Number(part) + Number(other);
    if (total <= 0) return 0;
    return (Number(part) / total) * 100;
  }

  private load(accountId: number): void {
    this.loading.set(true);
    this.selected.set(null);
    this.api
      .list(accountId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (statements) => {
          this.statements.set(statements);
          this.loading.set(false);
          if (statements[0]) this.open(statements[0]);
        },
        error: () => this.loading.set(false),
      });
  }
}
