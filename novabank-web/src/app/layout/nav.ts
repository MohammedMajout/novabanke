import { RoleName } from '../shared/models/api.models';

export interface NavItem {
  label: string;
  path: string;
  icon: string;
  roles: RoleName[];
  exact: boolean;
}

export const NAV_ITEMS: NavItem[] = [
  { label: 'Tableau de bord', path: '/app/dashboard', icon: 'dashboard', roles: ['CLIENT'], exact: true },
  { label: 'Profil', path: '/app/profile', icon: 'badge', roles: ['CLIENT'], exact: true },
  { label: 'Comptes', path: '/app/accounts', icon: 'account_balance', roles: ['CLIENT'], exact: false },
  { label: 'Virements', path: '/app/transfers', icon: 'swap_horiz', roles: ['CLIENT'], exact: false },
  { label: 'Clients', path: '/staff/customers', icon: 'groups', roles: ['ADVISOR', 'ADMIN'], exact: false },
  {
    label: 'Revue des virements',
    path: '/risk/transfers',
    icon: 'policy',
    roles: ['RISK_ANALYST', 'ADMIN', 'AUDITOR'],
    exact: false,
  },
  { label: 'Journal d’audit', path: '/audit/logs', icon: 'fact_check', roles: ['AUDITOR', 'ADMIN'], exact: false },
  { label: 'Utilisateurs', path: '/admin/users', icon: 'manage_accounts', roles: ['ADMIN'], exact: true },
  { label: 'Paramètres', path: '/admin/parameters', icon: 'tune', roles: ['ADMIN'], exact: true },
  { label: 'Relevés', path: '/admin/statement-jobs', icon: 'receipt_long', roles: ['ADMIN'], exact: true },
];
