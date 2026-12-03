import axios from 'axios';

export interface HealthResponse {
  status: string;
}

/**
 * Reads the Spring Boot Actuator health endpoint. Used only by the Phase 0
 * foundation shell to verify frontend/backend connectivity.
 */
export async function fetchHealth(): Promise<HealthResponse> {
  const { data } = await axios.get<HealthResponse>(
    import.meta.env.VITE_HEALTH_URL ?? '/actuator/health',
    { timeout: 5_000 },
  );
  return data;
}
