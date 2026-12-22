import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { requestContext } from '../../../core/http/http-context';
import { pageParams } from '../../../shared/http/page-params';
import { CreateTransfer, Transfer, TransferStatus } from '../../../shared/models/api.models';
import { PageResponse } from '../../../shared/models/page-response';

@Injectable({ providedIn: 'root' })
export class TransferApi {
  private readonly http = inject(HttpClient);

  create(body: CreateTransfer, idempotencyKey: string): Observable<Transfer> {
    return this.http.post<Transfer>('transfers', body, {
      context: requestContext({ skipToast: true, idempotencyKey }),
    });
  }

  mine(page: number, size: number): Observable<PageResponse<Transfer>> {
    return this.http.get<PageResponse<Transfer>>('transfers/my', {
      params: pageParams(page, size, 'createdAt,desc'),
    });
  }

  list(status: TransferStatus | '', page: number, size: number): Observable<PageResponse<Transfer>> {
    return this.http.get<PageResponse<Transfer>>('transfers', {
      params: pageParams(page, size, 'createdAt,desc', { status }),
    });
  }

  get(id: number): Observable<Transfer> {
    return this.http.get<Transfer>(`transfers/${id}`);
  }

  approve(id: number): Observable<Transfer> {
    return this.http.post<Transfer>(`transfers/${id}/approve`, {});
  }

  reject(id: number, reason: string): Observable<Transfer> {
    return this.http.post<Transfer>(`transfers/${id}/reject`, { reason }, {
      context: requestContext({ skipToast: true }),
    });
  }
}
