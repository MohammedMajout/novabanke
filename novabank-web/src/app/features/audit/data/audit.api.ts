import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { pageParams } from '../../../shared/http/page-params';
import { AuditLog, AuditOutcome } from '../../../shared/models/api.models';
import { PageResponse } from '../../../shared/models/page-response';

export interface AuditFilter {
  actor: string;
  action: string;
  outcome: AuditOutcome | '';
  from: string;
  to: string;
}

@Injectable({ providedIn: 'root' })
export class AuditApi {
  private readonly http = inject(HttpClient);

  search(filter: AuditFilter, page: number, size: number): Observable<PageResponse<AuditLog>> {
    return this.http.get<PageResponse<AuditLog>>('audit-logs', {
      params: pageParams(page, size, 'occurredAt,desc', {
        actor: filter.actor,
        action: filter.action,
        outcome: filter.outcome,
        from: filter.from,
        to: filter.to,
      }),
    });
  }
}
