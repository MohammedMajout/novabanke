import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { requestContext } from '../../../core/http/http-context';
import { pageParams } from '../../../shared/http/page-params';
import { Account, AccountType, Movement } from '../../../shared/models/api.models';
import { PageResponse } from '../../../shared/models/page-response';

@Injectable({ providedIn: 'root' })
export class AccountApi {
  private readonly http = inject(HttpClient);

  mine(): Observable<Account[]> {
    return this.http.get<Account[]>('accounts/my');
  }

  get(id: number): Observable<Account> {
    return this.http.get<Account>(`accounts/${id}`);
  }

  byCustomer(customerId: number): Observable<Account[]> {
    return this.http.get<Account[]>('accounts', { params: { customerId } });
  }

  movements(id: number, page: number, size: number): Observable<PageResponse<Movement>> {
    return this.http.get<PageResponse<Movement>>(`accounts/${id}/movements`, {
      params: pageParams(page, size, 'createdAt,desc'),
    });
  }

  open(type: AccountType): Observable<Account> {
    return this.http.post<Account>('accounts', { type }, { context: requestContext({ skipToast: true }) });
  }

  deposit(id: number, amount: number, label: string): Observable<Account> {
    return this.http.post<Account>(`accounts/${id}/deposits`, { amount, label }, {
      context: requestContext({ skipToast: true }),
    });
  }

  withdraw(id: number, amount: number, label: string): Observable<Account> {
    return this.http.post<Account>(`accounts/${id}/withdrawals`, { amount, label }, {
      context: requestContext({ skipToast: true }),
    });
  }

  block(id: number): Observable<Account> {
    return this.http.post<Account>(`accounts/${id}/block`, {});
  }

  unblock(id: number): Observable<Account> {
    return this.http.post<Account>(`accounts/${id}/unblock`, {});
  }

  close(id: number): Observable<Account> {
    return this.http.post<Account>(`accounts/${id}/close`, {});
  }
}
