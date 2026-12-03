import { useState } from 'react';
import { useAuth } from '@/contexts/AuthContext';
import { useNavigate } from 'react-router-dom';
import { RegisterForm } from '@/components/forms/RegisterForm';

export const RegisterPage: React.FC = () => {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [mode, setMode] = useState<'login' | 'register'>('register');

  const onSubmit = async (values: any) => {
    try {
      await register(values.email, values.password, values.fullName);
      notify('Registration successful! Please log in.', 'success');
      setMode('login');
    } catch (err: any) {
      notify(err.response?.data?.message || err.message || 'Registration failed', 'error');
    }
  };

  const onLogin = async (values: any) => {
    try {
      await register(values.email, values.password, values.fullName);
      notify('Login successful after registration', 'success');
      navigate('/');
    } catch (err: any) {
      notify(err.response?.data?.message || err.message || 'Login failed', 'error');
    }
  };

  const notify = (message: string, type: 'success' | 'error') => {
    window.alert(message);
  };

  return (
    <div className="min-h-screen bg-background text-ink p-6 sm:p-8">
      <div className="max-w-sm mx-auto bg-surface rounded-lg border border-rule p-8 sm:p-10">
        <h2 className="text-2xl font-display font-bold text-ink mb-4">
          {mode === 'register' ? 'Create Account' : 'Sign In'}
        </h2>

        {mode === 'register' && (
          <RegisterForm
            onSuccess={() => {
              notify('Registration successful! Please log in.', 'success');
              setMode('login');
            }}
            onFailure={() => {
            }}
          />
        )}

        {!mode === 'register' && (
          <div className="mt-4 text-center text-ink-secondary">
            Already have an account?
            <span
              onClick={() => setMode('login')}
              className="underline underline-primary cursor-pointer ml-2"
            >
              Sign In
            </span>
          </div>
        )}
      </div>
    </div>
  );
};