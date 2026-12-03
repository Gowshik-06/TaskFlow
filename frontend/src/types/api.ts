/**
 * Standard success envelope returned by DayFlow APIs.
 * Mirrors the backend ApiResponse record.
 */
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

/**
 * Standard error envelope. `errors` is present for validation failures.
 */
export interface ApiErrorResponse {
  success: false;
  message: string;
  errors?: Record<string, string>;
  timestamp?: string;
  path?: string;
}
