import axios from 'axios';

/**
 * Shared Axios instance for DayFlow API calls.
 *
 * The base URL is relative by default so the Vite dev proxy handles requests
 * during development. Deployments that serve the API from another origin can
 * set VITE_API_BASE_URL.
 */
export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? '/api/v1',
  timeout: 10_000,
  headers: {
    'Content-Type': 'application/json',
  },
});
