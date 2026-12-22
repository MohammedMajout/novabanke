import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { messageFrom, problemOf } from '../../../core/messages/error-messages';
import { applyServerErrors, fieldError } from '../../../shared/forms/form-errors';
import { passwordMatchValidator, passwordValidator, usernameValidator } from '../../../shared/forms/validators';

@Component({
  selector: 'nb-register',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatButtonModule, RouterLink],
  templateUrl: './register.html',
})
export class RegisterPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly formBuilder = inject(FormBuilder);
  protected readonly submitting = signal(false);
  protected readonly error = signal('');
  protected readonly form = this.formBuilder.nonNullable.group(
    {
      username: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(50), usernameValidator]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
      password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72), passwordValidator]],
      confirm: ['', Validators.required],
    },
    { validators: passwordMatchValidator },
  );

  protected invalid(name: 'username' | 'email' | 'password' | 'confirm'): string | null {
    if (name === 'confirm' && this.form.hasError('passwordMatch') && this.form.controls.confirm.touched) {
      return 'Les mots de passe ne correspondent pas';
    }
    return fieldError(this.form.controls[name]);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.error.set('');
    const { username, email, password } = this.form.getRawValue();
    this.auth.register({ username, email, password }).subscribe({
      next: () => void this.router.navigate(['/login'], { queryParams: { registered: '1' } }),
      error: (err: unknown) => {
        this.submitting.set(false);
        applyServerErrors(this.form, problemOf(err));
        this.error.set(messageFrom(err));
      },
    });
  }
}
