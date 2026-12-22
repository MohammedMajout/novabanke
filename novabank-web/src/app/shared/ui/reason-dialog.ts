import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { map, Observable } from 'rxjs';
import { fieldError } from '../forms/form-errors';

@Component({
  selector: 'nb-reason-dialog',
  imports: [MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, ReactiveFormsModule],
  template: `
    <h2 mat-dialog-title>{{ data.title }}</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="stack">
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Motif</mat-label>
          <textarea matInput rows="4" formControlName="reason" maxlength="500"></textarea>
          @if (error(); as message) {
            <mat-error>{{ message }}</mat-error>
          }
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" mat-dialog-close>Annuler</button>
      <button mat-flat-button color="warn" type="button" (click)="submit()">Refuser</button>
    </mat-dialog-actions>
  `,
})
export class ReasonDialog {
  private readonly dialogRef = inject(MatDialogRef<ReasonDialog, string>);
  protected readonly data = inject<{ title: string }>(MAT_DIALOG_DATA);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly form = this.formBuilder.nonNullable.group({
    reason: ['', [Validators.required, Validators.maxLength(500)]],
  });

  protected error(): string | null {
    return fieldError(this.form.controls.reason);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close(this.form.controls.reason.value.trim());
  }
}

export function askReason(dialog: MatDialog, title: string): Observable<string | null> {
  return dialog
    .open<ReasonDialog, { title: string }, string>(ReasonDialog, { data: { title }, width: '480px' })
    .afterClosed()
    .pipe(map((value) => (typeof value === 'string' && value.trim() ? value.trim() : null)));
}
