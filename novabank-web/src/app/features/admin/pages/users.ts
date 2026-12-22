import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { messageFrom, problemOf } from '../../../core/messages/error-messages';
import { ToastService } from '../../../core/messages/toast.service';
import { applyServerErrors, fieldError } from '../../../shared/forms/form-errors';
import { passwordValidator, usernameValidator } from '../../../shared/forms/validators';
import { RoleName, User } from '../../../shared/models/api.models';
import { ROLE_LABEL, USER_STATUS_LABEL } from '../../../shared/models/labels';
import { confirm } from '../../../shared/ui/confirm-dialog';
import { DataTable, TableColumn } from '../../../shared/ui/data-table';
import { PageHeader } from '../../../shared/ui/page-header';
import { UserApi } from '../data/user.api';

@Component({
  selector: 'nb-users',
  imports: [PageHeader, DataTable, ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  templateUrl: './users.html',
})
export class UsersPage {
  private readonly api = inject(UserApi);
  private readonly dialog = inject(MatDialog);
  private readonly toast = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly users = signal<User[]>([]);
  protected readonly loading = signal(true);
  protected readonly creating = signal(false);
  protected readonly error = signal('');
  protected readonly roles = Object.keys(ROLE_LABEL) as RoleName[];
  protected readonly roleLabel = ROLE_LABEL;
  protected readonly form = this.formBuilder.nonNullable.group({
    username: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(50), usernameValidator]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72), passwordValidator]],
    role: ['ADVISOR' as RoleName, Validators.required],
  });
  protected readonly columns: TableColumn<User>[] = [
    { key: 'username', header: 'Utilisateur', cell: (row) => row.username },
    { key: 'email', header: 'E-mail', cell: (row) => row.email },
    { key: 'roles', header: 'Rôles', cell: (row) => row.roles.map((role) => ROLE_LABEL[role as RoleName] ?? role).join(', ') },
    {
      key: 'status',
      header: 'Statut',
      cell: () => '',
      chip: (row) => ({
        label: USER_STATUS_LABEL[row.status],
        tone: row.status === 'ACTIVE' ? 'ok' : row.status === 'LOCKED' ? 'bad' : 'neutral',
      }),
    },
  ];

  constructor() {
    this.reload();
  }

  protected invalid(name: 'username' | 'email' | 'password' | 'role'): string | null {
    return fieldError(this.form.controls[name]);
  }

  protected create(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.api
      .create(this.form.getRawValue())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.toast.success('Utilisateur créé.');
          this.creating.set(false);
          this.form.reset({ username: '', email: '', password: '', role: 'ADVISOR' });
          this.reload();
        },
        error: (err: unknown) => {
          applyServerErrors(this.form, problemOf(err));
          this.error.set(messageFrom(err));
        },
      });
  }

  protected unlock(user: User): void {
    confirm(this.dialog, {
      title: 'Déverrouiller',
      message: `Remettre à zéro les échecs de connexion de ${user.username} ?`,
      confirmLabel: 'Déverrouiller',
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((accepted) => {
        if (!accepted) return;
        this.api
          .unlock(user.id)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe({
            next: () => {
              this.toast.success('Compteur d’échecs remis à zéro.');
              this.reload();
            },
            error: (err: unknown) => this.error.set(messageFrom(err)),
          });
      });
  }

  private reload(): void {
    this.loading.set(true);
    this.api
      .list()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (users) => {
          this.users.set(users);
          this.loading.set(false);
        },
        error: () => this.loading.set(false),
      });
  }
}
