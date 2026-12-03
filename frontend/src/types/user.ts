/**
 * User type mirrors the backend User entity fields exposed to the frontend.
 * Used by authentication context and API responses.
 */
export interface User {
  id: number;
  email: string;
  fullName: string;
  passwordHash: string;
  createdAt: string;
  updatedAt: string;
}