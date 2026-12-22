import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { requestContext } from '../../../core/http/http-context';
import { pageParams } from '../../../shared/http/page-params';
import { CreateCustomer, Customer, KycStatus, UpdateCustomer } from '../../../shared/models/api.models';
import { PageResponse } from '../../../shared/models/page-response';

@Injectable({ providedIn: 'root' })
export class CustomerApi {
  private readonly http = inject(HttpClient);

  me(): Observable<Customer> {
    return this.http.get<Customer>('customers/me', { context: requestContext({ skipToast: true }) });
  }

  create(body: CreateCustomer): Observable<Customer> {
    return this.http.post<Customer>('customers/me', body, { context: requestContext({ skipToast: true }) });
  }

  update(body: UpdateCustomer): Observable<Customer> {
    return this.http.put<Customer>('customers/me', body, { context: requestContext({ skipToast: true }) });
  }

  list(kycStatus: KycStatus | '', page: number, size: number): Observable<PageResponse<Customer>> {
    return this.http.get<PageResponse<Customer>>('customers', {
      params: pageParams(page, size, 'createdAt,desc', { kycStatus }),
    });
  }

  get(id: number): Observable<Customer> {
    return this.http.get<Customer>(`customers/${id}`);
  }

  approve(id: number): Observable<Customer> {
    return this.http.post<Customer>(`customers/${id}/kyc/approve`, {});
  }

  reject(id: number, reason: string): Observable<Customer> {
    return this.http.post<Customer>(`customers/${id}/kyc/reject`, { reason }, {
      context: requestContext({ skipToast: true }),
    });
  }
}
