import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { messageFrom, problemOf } from '../../../core/messages/error-messages';
import { ToastService } from '../../../core/messages/toast.service';
import { applyServerErrors, fieldError } from '../../../shared/forms/form-errors';
import { parameterKeyValidator } from '../../../shared/forms/validators';
import { Parameter } from '../../../shared/models/api.models';
import { formatWhen } from '../../../shared/models/labels';
import { DataTable, TableColumn } from '../../../shared/ui/data-table';
import { PageHeader } from '../../../shared/ui/page-header';
import { ParameterApi } from '../data/parameter.api';

@Component({
  selector: 'nb-parameters',
  imports: [PageHeader, DataTable, ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './parameters.html',
})
export class ParametersPage {
  private readonly api = inject(ParameterApi);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly rows = signal<Parameter[]>([]);
  protected readonly loading = signal(true);
  protected readonly creating = signal(false);
  protected readonly error = signal('');
  protected readonly selected = signal<Parameter | null>(null);
  protected readonly createForm = this.formBuilder.nonNullable.group({
    key: ['', [Validators.required, Validators.maxLength(100), parameterKeyValidator]],
    value: ['', [Validators.required, Validators.maxLength(500)]],
    description: ['', Validators.maxLength(255)],
  });
  protected readonly editForm = this.formBuilder.nonNullable.group({
    value: ['', [Validators.required, Validators.maxLength(500)]],
    description: ['', Validators.maxLength(255)],
  });
  protected readonly columns: TableColumn<Parameter>[] = [
    { key: 'key', header: 'Clé', cell: (row) => row.key },
    { key: 'value', header: 'Valeur', cell: (row) => row.value },
    { key: 'description', header: 'Description', cell: (row) => row.description || '—' },
    { key: 'updated', header: 'Mis à jour', cell: (row) => formatWhen(row.updatedAt) },
  ];

  constructor() {
    this.reload();
  }

  protected invalidCreate(name: 'key' | 'value' | 'description'): string | null {
    return fieldError(this.createForm.controls[name]);
  }

  protected choose(row: Parameter): void {
    this.selected.set(row);
    this.editForm.setValue({ value: row.value, description: row.description ?? '' });
  }

  protected create(): void {
    if (this.createForm.invalid) {
      this.createForm.markAllAsTouched();
      return;
    }
    this.api
      .create(this.createForm.getRawValue())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.toast.success('Paramètre créé.');
          this.creating.set(false);
          this.createForm.reset({ key: '', value: '', description: '' });
          this.reload();
        },
        error: (err: unknown) => {
          applyServerErrors(this.createForm, problemOf(err));
          this.error.set(messageFrom(err));
        },
      });
  }

  protected save(): void {
    const current = this.selected();
    if (!current || this.editForm.invalid) {
      this.editForm.markAllAsTouched();
      return;
    }
    this.api
      .update(current.key, this.editForm.getRawValue())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (updated) => {
          this.selected.set(updated);
          this.toast.success('Paramètre mis à jour.');
          this.reload();
        },
        error: (err: unknown) => {
          applyServerErrors(this.editForm, problemOf(err));
          this.error.set(messageFrom(err));
        },
      });
  }

  private reload(): void {
    this.loading.set(true);
    this.api
      .list()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (rows) => {
          this.rows.set(rows);
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
  }
}
