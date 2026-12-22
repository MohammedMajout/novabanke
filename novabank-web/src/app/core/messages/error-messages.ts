import { HttpErrorResponse } from '@angular/common/http';
import { ProblemDetail } from '../../shared/models/problem-detail';

const ERROR_MESSAGES: Record<string, string> = {
  INSUFFICIENT_FUNDS: 'Solde insuffisant.',
  ACCOUNT_CLOSED: 'Le compte est clôturé.',
  ACCOUNT_NOT_ACTIVE: 'Le compte n’est pas actif.',
  ACCOUNT_INVALID_STATE: 'Cette opération est impossible dans l’état actuel du compte.',
  ACCOUNT_BALANCE_NOT_ZERO: 'Le solde doit être à zéro pour clôturer le compte.',
  INVALID_AMOUNT: 'Le montant doit être strictement positif.',
  KYC_NOT_APPROVED: 'Le dossier KYC n’est pas approuvé.',
  CUSTOMER_PROFILE_REQUIRED: 'Créez votre profil client, puis reconnectez-vous.',
  CUSTOMER_UNDERAGE: 'Le client doit avoir au moins 18 ans.',
  CUSTOMER_ALREADY_EXISTS: 'Un profil client existe déjà pour cet utilisateur.',
  NATIONAL_ID_ALREADY_USED: 'Cette pièce d’identité est déjà enregistrée.',
  SAME_ACCOUNT: 'Les comptes source et destinataire sont identiques.',
  CURRENCY_MISMATCH: 'Les deux comptes n’ont pas la même devise.',
  TRANSFER_INVALID_STATE: 'Ce virement ne peut plus changer d’état.',
  IDEMPOTENCY_KEY_REUSED: 'Cette clé d’idempotence a déjà servi pour un autre virement.',
  USERNAME_ALREADY_EXISTS: 'Ce nom d’utilisateur est déjà utilisé.',
  EMAIL_ALREADY_EXISTS: 'Cette adresse e-mail est déjà utilisée.',
  VALIDATION_ERROR: 'Certaines informations sont invalides.',
  ACCESS_DENIED: 'Accès refusé : droits insuffisants.',
  AUTHENTICATION_FAILED: 'Identifiants invalides ou compte indisponible.',
  CONCURRENT_MODIFICATION: 'La ressource a été modifiée. Rechargez, puis réessayez.',
  DATA_INTEGRITY_VIOLATION: 'L’opération viole une contrainte d’intégrité.',
  RESOURCE_NOT_FOUND: 'Élément introuvable.',
  INTERNAL_ERROR: 'Une erreur interne est survenue.',
};

const DYNAMIC_CODES = new Set([
  'DAILY_LIMIT_EXCEEDED',
  'KYC_INVALID8STATE',
  'PARAMETER_ALREADY_EXISTS',
  'STATEMENT_ALREADY_GENERATED',
  'STATEMENT_JOB_RUNNING',
  'STATEMENT_JOB_RESTART_FAILED',
  'INVALID_PERIOD',
]);

export function problemOf(error: unknown): ProblemDetail | null {
  if (!(error instanceof HttpErrorResponse)) return null;
  const body = error.error;
  if (body && typeof body === 'object') return body as ProblemDetail;
  return { status: error.status, title: error.statusText, detail: error.message };
}

export function messageFrom(error: unknown): string {
  if (!(error instanceof HttpErrorResponse)) return 'Une erreur est survenue.';
  if (error.status === 0) {
    return 'Le serveur ne répond pas. Vérifiez que l’API est démarrée sur le port 8080.';
  }
  const body = problemOf(error);
  const code = body?.code;
  if (code && DYNAMIC_CODES.has(code) && body?.detail) return body.detail;
  if (code && ERROR_MESSAGES[code]) return ERROR_MESSAGES[code];
  if (body?.detail) return body.detail;
  if (error.status === 403) return ERROR_MESSAGES['ACCESS_DENIED'];
  return 'Une erreur est survenue.';
}
