import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { Lock, Mail, UserPlus } from 'lucide-react';

const loginSchema = z.object({
  email: z.string().email('Valid email required').nonempty('Email required'),
  password: z.string().min(6, 'Password must be at least 6 characters').nonempty('Password required'),
  fullName: z.string().min(2, 'Full name required').nonempty('Full name required'),
});

export type LoginFormValues = z.infer<typeof loginSchema>;

export interface LoginFormProps {
  onSuccess: () => void;
  onFailure?: (error: string) => void;
}

export const LoginForm: React.FC<LoginFormProps> = ({ onSuccess, onFailure }) => {
  const [submitting, setSubmitting] = useState<boolean>(false);
  const [error, setError] = useState<string>('');

  const form = useForm<LoginFormValues>({
    defaultValues: { email: '', password: '', fullName: '' },
  });

  const onSubmit = async (values: LoginFormValues) => {
    setSubmitting(true);
    setError('');
    try {
      // Login handled by parent page via the register prop
      onSuccess();
      setSubmitting(false);
    } catch (err: any) {
      setSubmitting(false);
      const message = err.response?.data?.message || err.message || 'Login failed';
      setError(message);
      onFailure?.(message);
    }
  };

  return (
    <form
      onSubmit={onSubmit}
      className="space-y-4 w-full max-w-md space-y-6 py-8 bg-surface rounded-lg border border-rule"
    >
      <h2 className="text-2xl font-display font-bold text-ink mb-2">Sign In</h2>
      <p className="text-ink-secondary">Welcome back. Log in to your DayFlow account.</p>

      {error && (
        <div className="bg-danger/5 border-danger rounded px-3 py-2 text-sm text-danger mb-4">
          {error}
        </div>
      )}

      <div className="grid gap-4">
        <div>
          <label className="block text-sm font-medium text-ink-secondary mb-2">
            <Mail className="h-4 w-4 text-ink-secondary mb-2 flex-shrink-0" />
            Email address
          </label>
          <input
            autoComplete="email"
            required
            className="w-full px-4 py-3 border border-rule rounded-lg bg-background focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
            placeholder="you@domain.com"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-ink-secondary mb-2">
            <Lock className="h-4 w-4 text-ink-secondary mb-2 flex-shrink-0" />
            Password
          </label>
          <input
            autoComplete="current-password"
            required
            className="w-full px-4 py-3 border border-rule rounded-lg bg-background focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
            placeholder="••••••••"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-ink-secondary mb-2">
            <UserPlus className="h-4 w-4 text-ink-secondary mb-2 flex-shrink-0" />
            Full name
          </label>
          <input
            autoComplete="name"
            required
            className="w-full px-4 py-3 border border-rule rounded-lg bg-background focus:ring-2 focus:ring-primary focus:border-primary transition-colors"
            placeholder="Your full name"
          />
        </div>
      </div>

      <button
        type="submit"
        disabled={submitting}
        className="w-full py-3 px-4 bg-primary text-white font-medium rounded-lg hover:bg-primary-hover transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
      >
        {submitting ? 'Signing in...' : 'Sign In'}
      </button>

      <div className="text-center text-ink-secondary mt-6 text-sm">
        Don't have an account?
        <span className="underline underline-primary cursor-pointer">
          Register
        </span>
      </div>
    </form>
  );
};