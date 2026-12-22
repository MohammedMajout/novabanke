export type RoleName = 'CLIENT' | 'ADVISOR' | 'RISK_ANALYST' | 'AUDITOR' | 'ADMIN';
export type UserStatus = 'ACTIVE' | 'DISABLED' | 'LOCKED';
export type KycStatus = 'PENDING' | 'APPROVED' | 'REJECTED';
export type AccountType = 'CURRENT' | 'SAVINGS';
export type AccountStatus = 'ACTIVE' | 'BLOCKED' | 'CLOSED';
export type MovementType = 'DEBIT' | 'CREDIT';
export type TransferStatus = 'PENDING_REVIEW' | 'COMPLETED' | 'REJECTED';
export type AuditOutcome = 'SUCCESS' | 'FAILURE';

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface User {
  id: number;
  username: string;
  email: string;
  status: UserStatus;
  roles: string[];
}

export interface Address {
  addressLine: string;
  city: string;
  postalCode: string | null;
  country: string;
}

export interface Customer {
  id: number;
  userId: number;
  firstName: string;
  lastName: string;
  birthDate: string;
  nationalId: string;
  phone: string;
  address: Address;
  kycStatus: KycStatus;
  kycRejectionReason: string | null;
  kycReviewedBy: string | null;
  kycReviewedAt: string | null;
  createdAt: string;
}

export interface CreateCustomer {
  firstName: string;
  lastName: string;
  birthDate: string;
  nationalId: string;
  phone: string;
  address: Address;
}

export interface UpdateCustomer {
  phone: string;
  address: Address;
}

export interface Account {
  id: number;
  accountNumber: string;
  type: AccountType;
  customerId: number;
  currency: string;
  status: AccountStatus;
  balance: number;
  availableBalance: number;
  overdraftLimit: number | null;
  interestRate: number | null;
  createdAt: string;
}

export interface Movement {
  id: number;
  type: MovementType;
  amount: number;
  balanceAfter: number;
  label: string | null;
  reference: string | null;
  createdAt: string;
}

export interface Transfer {
  id: number;
  reference: string;
  fromAccountNumber: string;
  toAccountNumber: string;
  amount: number;
  currency: string;
  label: string | null;
  status: TransferStatus;
  reviewReason: string | null;
  rejectionReason: string | null;
  reviewedBy: string | null;
  reviewedAt: string | null;
  executedAt: string | null;
  createdAt: string;
}

export interface CreateTransfer {
  fromAccountNumber: string;
  toAccountNumber: string;
  amount: number;
  label: string | null;
}

export interface AuditLog {
  id: number;
  occurredAt: string;
  actor: string | null;
  action: string;
  target: string | null;
  details: string | null;
  outcome: AuditOutcome;
  errorType: string | null;
  errorMessage: string | null;
  ipAddress: string | null;
}

export interface Parameter {
  key: string;
  value: string;
  description: string | null;
  updatedAt: string | null;
  updatedBy: string | null;
}

export interface Statement {
  id: number;
  accountId: number;
  accountNumber: string;
  currency: string;
  year: number;
  month: number;
  openingBalance: number;
  closingBalance: number;
  totalCredits: number;
  totalDebits: number;
  creditCount: number;
  debitCount: number;
  generatedAt: string;
}

export interface StepSummary {
  name: string;
  status: string;
  read: number;
  written: number;
  filtered: number;
  skipped: number;
  commits: number;
  rollbacks: number;
}

export interface JobRun {
  executionId: number;
  period: string | null;
  status: string;
  exitCode: string | null;
  startTime: string | null;
  endTime: string | null;
  steps: StepSummary[];
}
