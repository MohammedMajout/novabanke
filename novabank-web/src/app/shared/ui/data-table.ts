import { Component, computed, input, output } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTableModule } from '@angular/material/table';
import { ChipTone, StatusChip } from './status-chip';
import { EmptyState } from './empty-state';

export interface ChipView {
  label: string;
  tone: ChipTone;
}

export interface TableColumn<T> {
  key: string;
  header: string;
  align?: 'start' | 'end';
  cell: (row: T) => string;
  chip?: (row: T) => ChipView;
}

@Component({
  selector: 'nb-data-table',
  imports: [MatTableModule, MatPaginatorModule, MatProgressSpinnerModule, MatIconModule, StatusChip, EmptyState],
  template: `
    @if (loading()) {
      <div class="loading-block"><mat-spinner diameter="36" /></div>
    } @else if (rows().length === 0) {
      <nb-empty-state [title]="emptyTitle()" [message]="emptyMessage()" icon="inbox" />
    } @else {
      <div class="table-wrap">
        <table mat-table [dataSource]="rows()">
          @for (col of columns(); track col.key) {
            <ng-container [matColumnDef]="col.key">
              <th mat-header-cell *matHeaderCellDef [class.num]="col.align === 'end'">{{ col.header }}</th>
              <td mat-cell *matCellDef="let row" [class.num]="col.align === 'end'">
                @if (col.chip; as chipOf) {
                  <nb-status-chip [label]="chipOf(row).label" [tone]="chipOf(row).tone" />
                } @else {
                  {{ col.cell(row) }}
                }
              </td>
            </ng-container>
          }
          <tr mat-header-row *matHeaderRowDef="keys()"></tr>
          <tr
            mat-row
            *matRowDef="let row; columns: keys()"
            [class.clickable]="clickable()"
            (click)="onRow(row)"
          ></tr>
        </table>
      </div>
    }
    @if (paged() && total() > size()) {
      <mat-paginator
        [length]="total()"
        [pageIndex]="page()"
        [pageSize]="size()"
        [pageSizeOptions]="[10, 20, 50]"
        (page)="onPage($event)"
      />
    }
  `,
})
export class DataTable<T> {
  readonly columns = input.required<TableColumn<T>[]>();
  readonly rows = input.required<T[]>();
  readonly loading = input(false);
  readonly paged = input(true);
  readonly page = input(0);
  readonly size = input(20);
  readonly total = input(0);
  readonly clickable = input(false);
  readonly emptyTitle = input('Aucun résultat');
  readonly emptyMessage = input('');
  readonly pageChange = output<{ page: number; size: number }>();
  readonly rowClick = output<T>();
  protected readonly keys = computed(() => this.columns().map((column) => column.key));

  protected onPage(event: PageEvent): void {
    this.pageChange.emit({ page: event.pageIndex, size: event.pageSize });
  }

  protected onRow(row: T): void {
    if (this.clickable()) this.rowClick.emit(row);
  }
}
