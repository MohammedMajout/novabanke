import { HttpParams } from '@angular/common/http';

export function pageParams(
  page: number,
  size: number,
  sort: string,
  extra: Record<string, string | number | null | undefined> = {},
): HttpParams {
  let params = new HttpParams().set('page', page).set('size', size).set('sort', sort);
  for (const [key, value] of Object.entries(extra)) {
    if (value !== null && value !== undefined && value !== '') {
      params = params.set(key, String(value));
    }
  }
  return params;
}
