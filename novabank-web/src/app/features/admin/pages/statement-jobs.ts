import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { messageFrom, problemOf } from '../../../core/messages/error-messages';
import { fieldError } from '../../../shared/forms/form-errors';
import { periodValidator } from '../../../shared/forms/validators';
import { JobRun } from '../../../shared/models/api.models';
import { formatWhen } from '../../../shared/models/labels';
import { PageHeader } from '../../../shared/ui/page-header';
import { StatusChip } from '../../../shared/ui/status-chip';
import { StatementApi } from '../../statements/data/statement.api';

const TERMINAL = new Set(['COMPLETED', 'FAILED', 'STOPPED', 'ABANDONED']);

@Component({
  selector: 'nb-statement-jobs',
  imports: [PageHeader, ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatButtonModule, StatusChip],
  templateUrl: './statement-jobs.html',
})
export class StatementJobsPage {
  private readonly api = inject(StatementApi);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder);
  private timer = 0;
  protected readonly launching = signal(false);
  protected readonly error = signal('');
  protected readonly job = signal<JobRun | null>(null);
  protected readonly formatWhen = formatWhen;
  protected readonly form = this.formBuilder.nonNullable.group({
    period: ['', [Validators.required, periodValidator]],
  });

  constructor() {
    this.destroyRef.onDestroy(() => window.clearTimeout(this.timer));
  }

  protected invalid(): string | null {
    return fieldError(this.form.controls.period);
  }

  protected tone(): 'ok' | 'wait' | 'bad' | 'neutral' {
    const status = this.job()?.status;
    if (status === 'COMPLETED') return 'ok';
    if (status === 'FAILED' || status === 'ABANDONED') return 'bad';
    if (!status || TERMINAL.has(status)) return 'neutral';
    return 'wait';
  }

  protected launch(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.launching.set(true);
    this.error.set('');
    this.api
      .launch(this.form.controls.period.value)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (job) => {
          this.launching.set(false);
          this.job.set(job);
          this.poll(job.executionId);
        },
        error: (err: unknown) => {
          this.launching.set(false);
          const problem = problemOf(err);
          if (problem?.errors?.length) this.form.controls.period.setErrors({ server: problem.errors[0].message });
          this.error.set(messageFrom(err));
        },
      });
  }

  private poll(executionId: number): void {
    window.clearTimeout(this.timer);
    this.api
      .status(executionId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (job) => {
          this.job.set(job);
          if (!TERMINAL.has(job.status)) {
            this.timer = window.setTimeout(() => this.poll(executionId), 2000);
          }
        },
        error: (err: unknown) => this.error.set(messageFrom(err)),
      });
  }
}
