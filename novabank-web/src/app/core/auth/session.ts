import { RoleName } from '../../shared/models/api.models';

export interface Session {
  username: string;
  userId: number;
  roles: string[];
  customerId: number | null;
  expiresAt: number;
}

interface JwtPayload {
  sub?: string;
  uid?: number | string;
  cid?: number | string;
  roles?: string | string[];
  exp?: number;
}

export function readSession(token: string): Session | null {
  try {
    const part = token.split('.')[1];
    if (!part) return null;
    const json = atob(part.replace(/-/g, '+').replace(/_/g, '/'));
    const payload = JSON.parse(json) as JwtPayload;
    if (!payload.sub || payload.uid == null) return null;
    const roles = Array.isArray(payload.roles)
      ? payload.roles
      : payload.roles
        ? [payload.roles]
        : [];
    return {
      username: payload.sub,
      userId: Number(payload.uid),
      roles,
      customerId: payload.cid == null ? null : Number(payload.cid),
      expiresAt: Number(payload.exp ?? 0) * 1000,
    };
  } catch {
    return null;
  }
}

export function hasRole(roles: string[], role: RoleName): boolean {
  return roles.includes(role);
}
