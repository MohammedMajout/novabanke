export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export function emptyPage<T>(): PageResponse<T> {
  return { content: [], page: 0, size: 20, totalElements: 0, totalPages: 0 };
}
