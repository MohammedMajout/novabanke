import {
  AccountStatus,
  AccountType,
  AuditOutcome,
  KycStatus,
  MovementType,
  RoleName,
  TransferStatus,
  UserStatus,
} from './api.models';

export const ROLE_LABEL: Record<RoleName, string> = {
  CLIENT: 'Client',
  ADVISOR: 'Conseiller',
  RISK_ANALYST: 'Analyste risque',
  AUDITOR: 'Auditeur',
  ADMIN: 'Administrateur',
};

export const KYC_LABEL: Record<KycStatus, string> = {
  PENDING: 'En attente',
  APPROVED: 'Validé',
  REJECTED: 'Refusé',
};

export const ACCOUNT_TYPE_LABEL: Record<AccountType, string> = {
  CURRENT: 'Compte courant',
  SAVINGS: 'Compte épargne',
};

export const ACCOUNT_STATUS_LABEL: Record<AccountStatus, string> = {
  ACTIVE: 'Actif',
  BLOCKED: 'Bloqué',
  CLOSED: 'Clôturé',
};

export const MOVEMENT_LABEL: Record<MovementType, string> = {
  CREDIT: 'Crédit',
  DEBIT: 'Débit',
};

export const USER_STATUS_LABEL: Record<UserStatus, string> = {
  ACTIVE: 'Actif',
  DISABLED: 'Désactivé',
  LOCKED: 'Verrouillé',
};

export const AUDIT_OUTCOME_LABEL: Record<AuditOutcome, string> = {
  SUCCESS: 'Succès',
  FAILURE: 'Échec',
};

export function transferLabel(status: TransferStatus, audience: 'client' | 'staff'): string {
  if (status === 'PENDING_REVIEW') {
    return audience === 'client' ? 'En cours de traitement' : 'En revue';
  }
  if (status === 'COMPLETED') return 'Exécuté';
  return 'Rejeté';
}

export function formatMoney(value: number | string | null | undefined, currency = 'MAD'): string {
  if (value === null || value === undefined || value === '') return '—';
  const amount = typeof value === 'number' ? value : Number(value);
  if (Number.isNaN(amount)) return '—';
  return new Intl.NumberFormat('fr-MA', { style: 'currency', currency }).format(amount);
}

export function maskAccount(value: string | null | undefined): string {
  if (!value) return '—';
  if (value.length <= 6) return value;
  return `${value.slice(0, 2)} ···· ${value.slice(-4)}`;
}

export function formatWhen(value: string | null | undefined): string {
  if (!value) return '—';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return new Intl.DateTimeFormat('fr-MA', { dateStyle: 'medium', timeStyle: 'short' }).format(date);
}

export function formatDay(value: string | null | undefined): string {
  if (!value) return '—';
  const date = new Date(value.includes('T') ? value : `${value}T00:00:00`);
  if (Number.isNaN(date.getTime())) return value;
  return new Intl.DateTimeFormat('fr-MA', { dateStyle: 'long' }).format(date);
}

export function formatPeriod(year: number, month: number): string {
  return new Intl.DateTimeFormat('fr-MA', { month: 'long', year: 'numeric' }).format(
    new Date(year, month - 1, 1),
  );
}

export function formatRate(value: number | null | undefined): string {
  if (value === null || value === undefined) return '—';
  return new Intl.NumberFormat('fr-MA', { style: 'percent', maximumFractionDigits: 2 }).format(value);
}
