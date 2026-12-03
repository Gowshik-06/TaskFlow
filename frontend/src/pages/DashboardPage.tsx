import { Outlet } from 'react-router-dom';
import { useAuth } from '@/contexts/AuthContext';

/**
 * Dashboard page — the main shell shown after authentication.
 *
 * Displays a personalized greeting and provides quick access to core features:
 * Today's task overview, weekly progress, productivity widgets.
 *
 * This is the Phase 3 foundation: the shell is in place. Feature widgets
 * (task lists, calendar, progress charts) will be added in later approved phases.
 */
export const DashboardPage: React.FC = () => {
  const { user } = useAuth();

  return (
    <div className="min-h-screen bg-background text-ink">
      <nav className="border-b border-rule bg-white/50 sticky top-0 z-20 bg-background/80 backdrop-blur-sm">
        <div className="max-w-read mx-auto flex items-center justify-between px-6 py-4">
          <h1 className="font-display text-xl font-bold">DayFlow</h1>
          <div className="hidden sm:flex items-center gap-4">
            <span className="text-ink-secondary text-sm">Welcome,</span>
            <span className="font-medium" id="userDisplay">
              {user?.fullName || user?.email?.split('@')[0] || ''}
            </span>
          </div>
        </div>
      </nav>

      <main className="max-w-read mx-auto p-6">
        <Outlet />
      </main>
    </div>
  );
};