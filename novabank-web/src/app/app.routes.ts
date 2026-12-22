import { Routes } from '@angular/router';
import { authGuard, guestGuard, homeGuard } from './core/auth/auth.guard';
import { profileGuard } from './core/auth/profile.guard';
import { roleGuard } from './core/auth/role.guard';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/pages/login').then((m) => m.LoginPage),
  },
  {
    path: 'register',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/pages/register').then((m) => m.RegisterPage),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/shell/shell').then((m) => m.Shell),
    children: [
      { path: '', pathMatch: 'full', canActivate: [homeGuard], children: [] },
      {
        path: 'app',
        canActivate: [roleGuard(['CLIENT'])],
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
          {
            path: 'profile',
            loadComponent: () => import('./features/customer/pages/profile').then((m) => m.ProfilePage),
          },
          {
            path: 'dashboard',
            canActivate: [profileGuard],
            loadComponent: () => import('./features/accounts/pages/dashboard').then((m) => m.DashboardPage),
          },
          {
            path: 'accounts',
            canActivate: [profileGuard],
            loadComponent: () => import('./features/accounts/pages/account-list').then((m) => m.AccountListPage),
          },
          {
            path: 'accounts/:id',
            canActivate: [profileGuard],
            loadComponent: () => import('./features/accounts/pages/account-detail').then((m) => m.AccountDetailPage),
          },
          {
            path: 'transfers/new',
            canActivate: [profileGuard],
            loadComponent: () => import('./features/transfers/pages/transfer-form').then((m) => m.TransferFormPage),
          },
          {
            path: 'transfers',
            canActivate: [profileGuard],
            loadComponent: () => import('./features/transfers/pages/my-transfers').then((m) => m.MyTransfersPage),
          },
        ],
      },
      {
        path: 'staff',
        canActivate: [roleGuard(['ADVISOR', 'ADMIN'])],
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'customers' },
          {
            path: 'customers',
            loadComponent: () => import('./features/staff/pages/customer-list').then((m) => m.CustomerListPage),
          },
          {
            path: 'customers/:id',
            loadComponent: () => import('./features/staff/pages/customer-detail').then((m) => m.CustomerDetailPage),
          },
          {
            path: 'accounts/:id',
            canActivate: [roleGuard(['ADVISOR'])],
            loadComponent: () => import('./features/staff/pages/account-ops').then((m) => m.AccountOpsPage),
          },
        ],
      },
      {
        path: 'risk',
        canActivate: [roleGuard(['RISK_ANALYST', 'ADMIN', 'AUDITOR'])],
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'transfers' },
          {
            path: 'transfers',
            loadComponent: () =>
              import('./features/risk/pages/pending-transfers').then((m) => m.PendingTransfersPage),
          },
        ],
      },
      {
        path: 'audit',
        canActivate: [roleGuard(['AUDITOR', 'ADMIN'])],
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'logs' },
          {
            path: 'logs',
            loadComponent: () => import('./features/audit/pages/audit-log-search').then((m) => m.AuditLogPage),
          },
        ],
      },
      {
        path: 'admin',
        canActivate: [roleGuard(['ADMIN'])],
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'users' },
          {
            path: 'users',
            loadComponent: () => import('./features/admin/pages/users').then((m) => m.UsersPage),
          },
          {
            path: 'parameters',
            loadComponent: () => import('./features/admin/pages/parameters').then((m) => m.ParametersPage),
          },
          {
            path: 'statement-jobs',
            loadComponent: () =>
              import('./features/admin/pages/statement-jobs').then((m) => m.StatementJobsPage),
          },
        ],
      },
      {
        path: 'forbidden',
        loadComponent: () => import('./features/auth/pages/forbidden').then((m) => m.ForbiddenPage),
      },
    ],
  },
  { path: '**', canActivate: [homeGuard], children: [] },
];
