export type Role = 'STUDENT' | 'COMPANY' | 'ADMIN' | 'SCHOOL';

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}
