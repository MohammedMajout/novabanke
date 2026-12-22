import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { AccountType } from '../../../shared/models/api.models';

@Component({
  selector: 'nb-open-account',
  imports: [ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatSelectModule],
  template: `
    <h2 mat-dialog-title>Ouvrir un compte</h2>
    <mat-dialog-content>
      <form [formGroup]="form" class="stack">
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Type</mat-label>
          <mat-select formControlName="type">
            <mat-option value="CURRENT">Compte courant</mat-option>
            <mat-option value="SAVINGS">Compte épargne</mat-option>
          </mat-select>
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" mat-dialog-close>Annuler</button>
      <button mat-flat-button color="primary" type="button" (click)="close()">Ouvrir</button>
    </mat-dialog-actions>
  `,
})
export class OpenAccountDialog {
  private readonly dialogRef = inject(MatDialogRef<OpenAccountDialog, AccountType>);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly form = this.formBuilder.nonNullable.group({
    type: ['CURRENT' as AccountType, Validators.required],
  });

  protected close(): void {
    if (this.form.invalid) return;
    this.dialogRef.close(this.form.controls.type.value);
  }
}
