import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { TokenResponse } from '../../shared/models/api.models';
import { AuthService } from './auth.service';
import { TokenStore } from './token.store';

describe('AuthService.refreshOnce', () => {
  let service: AuthService;
  let http: HttpTestingController;
  let store: TokenStore;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([]), AuthService, TokenStore],
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
    store = TestBed.inject(TokenStore);
    store.save({ accessToken: 'old', refreshToken: 'refresh-1', tokenType: 'Bearer', expiresIn: 900 });
  });

  afterEach(() => http.verify());

  it('shares one refresh call between concurrent requests', () => {
    const received: TokenResponse[] = [];
    service.refreshOnce().subscribe((tokens) => received.push(tokens));
    service.refreshOnce().subscribe((tokens) => received.push(tokens));

    const request = http.expectOne('auth/refresh');
    expect(request.request.body).toEqual({ refreshToken: 'refresh-1' });
    request.flush({ accessToken: 'new', refreshToken: 'refresh-2', tokenType: 'Bearer', expiresIn: 900 });

    expect(received).toHaveLength(2);
    expect(store.accessToken()).toBe('new');
    expect(store.refreshToken()).toBe('refresh-2');
  });
});
