import { render, screen } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { describe, expect, it, vi } from 'vitest';
import App from './App';

vi.mock('./services/healthService', () => ({
  fetchHealth: vi.fn().mockResolvedValue({ status: 'UP' }),
}));

describe('App', () => {
  it('renders the DayFlow foundation shell', () => {
    const queryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });

    render(
      <QueryClientProvider client={queryClient}>
        <App />
      </QueryClientProvider>,
    );

    expect(
      screen.getByRole('heading', { name: 'DayFlow' }),
    ).toBeInTheDocument();
  });
});
