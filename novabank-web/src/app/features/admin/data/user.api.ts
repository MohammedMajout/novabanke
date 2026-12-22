import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { requestContext } from '../../../core/http/http-context';
import { RoleName, User } from '../../../shared/models/api.models';

export interface CreateUser {
  username: string;
  email: string;
  password: string;
  role: RoleName;
}

@Injectable({ providedIn: 'root' })
export class UserApi {
  private readonly http = inject(HttpClient);

  list(): Observable<User[]> {
    return this.http.get<User[]>('users');
  }

  create(body: CreateUser): Observable<User> {
    return this.http.post<User>('users', body, { context: requestContext({ skipToast: true }) });
  }

  unlock(id: number): Observable<User> {
    return this.http.post<User>(`users/${id}/unlock`, {});
  }
}
