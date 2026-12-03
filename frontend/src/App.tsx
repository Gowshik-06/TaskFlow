import { useQuery } from '@tanstack/react-query';
import type { ReactNode } from 'react';
import { fetchHealth } from './services/healthService';

/**
 * Phase 0 foundation shell.
 *
 * This is not a product feature. It verifies that the React, Tailwind,
 * TanStack Query, and Axios setup is wired together and that the frontend can
 * reach the backend health endpoint. Feature routes are added in later
 * approved phases.
 */

type ConnectionState = 'checking' | 'connected' | 'unavailable';

const connection: Record<
  ConnectionState,
  { label: string; tone: string; marker: string }
> = {
  checking: {
    label: 'Checking',
    tone: 'text-ink-secondary',
    marker: 'border border-rule-strong bg-transparent',
  },
  connected: {
    label: 'Connected',
    tone: 'text-success',
    marker: 'border border-success bg-success',
  },
  unavailable: {
    label: 'Unavailable',
    tone: 'text-danger',
    marker: 'border border-danger bg-danger',
  },
};

const connectionDetail: Record<ConnectionState, string> = {
  checking: 'Requesting the service health endpoint.',
  connected: 'The frontend reached the Spring Boot service.',
  unavailable:
    'The frontend cannot reach the Spring Boot service. Start the backend on port 8080.',
};

/** Shared column geometry: a label gutter, a spine, then the content column. */
const sheetRow =
  'grid grid-cols-[4.5rem_minmax(0,1fr)] px-5 sm:grid-cols-[5.5rem_minmax(0,1fr)] sm:px-8';

const sheetColumn = 'border-l border-rule pl-4 sm:pl-6';

/**
 * One row of the day sheet: a label in the margin, content across the spine.
 * The rules separate real sections, so they carry meaning rather than
 * decoration.
 */
function SheetRow({ label, children }: { label: string; children: ReactNode }) {
  return (
    <div className={sheetRow}>
      <dt className="py-5 pr-3 text-2xs text-ink-secondary">{label}</dt>
      <dd className={`${sheetColumn} border-t border-rule py-5 text-sm`}>
        {children}
      </dd>
    </div>
  );
}

function App() {
  const health = useQuery({
    queryKey: ['health'],
    queryFn: fetchHealth,
    retry: 0,
  });

  const state: ConnectionState = health.isPending
    ? 'checking'
    : health.isError
      ? 'unavailable'
      : 'connected';

  const current = connection[state];

  const weekday = new Intl.DateTimeFormat('en-GB', { weekday: 'short' }).format(
    new Date(),
  );
  const dayAndMonth = new Intl.DateTimeFormat('en-GB', {
    day: '2-digit',
    month: 'short',
  }).format(new Date());

  return (
    <div className="min-h-screen bg-background text-ink">
      <div className="mx-auto max-w-read pb-24 pt-12 lg:pt-16">
        <header className={sheetRow}>
          <p className="pt-1 pr-3 text-2xs text-ink-secondary">
            <span className="block">{weekday}</span>
            <span className="block">{dayAndMonth}</span>
          </p>
          <div className={`${sheetColumn} pb-6`}>
            <h1 className="font-display text-title">DayFlow</h1>
            <p className="mt-2 text-sm text-ink-secondary">
              Personal and academic work, held in one day.
            </p>
          </div>
        </header>

        <dl className="mt-2">
          <SheetRow label="phase">
            <p>
              Phase 0
              <span className="text-ink-secondary"> Foundation</span>
            </p>
            <p className="mt-1 text-ink-secondary">
              The repository, build tooling, and API connection are in place. No
              product features are built yet.
            </p>
          </SheetRow>

          <SheetRow label="backend">
            <p role="status" aria-live="polite" className="flex items-center gap-2">
              <span
                aria-hidden="true"
                className={`h-2 w-2 shrink-0 rounded-[1px] ${current.marker}`}
              />
              <span className={`font-medium ${current.tone}`}>
                {current.label}
              </span>
            </p>
            <p className="mt-1 text-ink-secondary">{connectionDetail[state]}</p>
          </SheetRow>

          <SheetRow label="schema">
            <p>
              Nine tables
              <span className="text-ink-secondary"> in migration V1</span>
            </p>
            <p className="mt-1 text-ink-secondary">
              Flyway applies them to dayflow_db the first time the backend
              connects to MySQL.
            </p>
          </SheetRow>

          <SheetRow label="next">
            <p>Registration and sign-in</p>
            <p className="mt-1 text-ink-secondary">
              Phase 1, awaiting approval.
            </p>
          </SheetRow>
        </dl>
      </div>
    </div>
  );
}

export default App;
