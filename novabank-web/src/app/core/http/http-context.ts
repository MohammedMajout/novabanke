import { HttpContext, HttpContextToken } from '@angular/common/http';

export const SKIP_ERROR_TOAST = new HttpContextToken<boolean>(() => false);
export const IDEMPOTENCY_KEY = new HttpContextToken<string | null>(() => null);

export function requestContext(options?: {
  skipToast?: boolean;
  idempotencyKey?: string | null;
}): HttpContext {
  const context = new HttpContext();
  if (options?.skipToast) context.set(SKIP_ERROR_TOAST, true);
  if (options?.idempotencyKey) context.set(IDEMPOTENCY_KEY, options.idempotencyKey);
  return context;
}
