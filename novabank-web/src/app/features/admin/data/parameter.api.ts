import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { requestContext } from '../../../core/http/http-context';
import { Parameter } from '../../../shared/models/api.models';

@Injectable({ providedIn: 'root' })
export class ParameterApi {
  private readonly http = inject(HttpClient);

  list(): Observable<Parameter[]> {
    return this.http.get<Parameter[]>('parameters');
  }

  create(body: { key: string; value: string; description: string }): Observable<Parameter> {
    return this.http.post<Parameter>('parameters', body, { context: requestContext({ skipToast: true }) });
  }

  update(key: string, body: { value: string; description: string }): Observable<Parameter> {
    return this.http.put<Parameter>(`parameters/${encodeURIComponent(key)}`, body, {
      context: requestContext({ skipToast: true }),
    });
  }
}
