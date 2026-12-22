import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { requestContext } from '../../../core/http/http-context';
import { JobRun, Statement } from '../../../shared/models/api.models';

@Injectable({ providedIn: 'root' })
export class StatementApi {
  private readonly http = inject(HttpClient);

  list(accountId: number): Observable<Statement[]> {
    return this.http.get<Statement[]>(`accounts/${accountId}/statements`);
  }

  get(accountId: number, year: number, month: number): Observable<Statement> {
    return this.http.get<Statement>(`accounts/${accountId}/statements/${year}/${month}`);
  }

  launch(period: string): Observable<JobRun> {
    return this.http.post<JobRun>('admin/statement-jobs', { period }, {
      context: requestContext({ skipToast: true }),
    });
  }

  status(executionId: number): Observable<JobRun> {
    return this.http.get<JobRun>(`admin/statement-jobs/${executionId}`, {
      context: requestContext({ skipToast: true }),
    });
  }
}
