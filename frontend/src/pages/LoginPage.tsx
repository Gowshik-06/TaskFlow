import { useState } from 'react';
import { useAuth } from '@/contexts/AuthContext';
import { useNavigate } from 'react-router-dom';
import { LoginForm } from '@/components/forms/LoginForm';

export const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [registerError, setRegisterError] = useState<string>('');

  const onSubmit = async (values: any) => {
    try {
      await login(values.email, values.password, values.fullName);
      notify('Login successful', 'success');
      navigate('/');
    } catch (err: any) {
      notify(err.response?.data?.message || err.message || 'Login failed', 'error');
    }
  };

  const onRegister = async (values: any) => {
    try {
      await login(values.email, values.password, values.fullName);
      setMode('register');
      setRegisterError('');
      notify('Registration successful! Please log in.', 'success');
    } catch (err: any) {
      setRegisterError(err.response?.data?.message || err.message || 'Registration failed');
      notify(setRegisterError, 'error');
    }
  };

  const notify = (message: string, type: 'success' | 'error') => {
    window.alert(message);
  };

  return (
    <div className="min-h-screen bg-background text-ink p-6 sm:p-8">
      <div className="max-w-sm mx-auto bg-surface rounded-lg border border-rule p-8 sm:p-10">
        <h2 className="text-2xl font-display font-bold text-ink mb-4">
          {mode === 'login' ? 'Sign In' : 'Create Account'}
        </h2>

        {mode === 'register' && (
          <div className="bg-danger/5 border-danger rounded px-4 py-3 mb-4 text-sm text-danger">
            {registerError}
          </div>
        )}

        {mode === 'login' && (
          <p className="mt-2 text-sm text-ink-secondary">
            Don't have an account? <span onClick={() => setMode('register')} className="underline underline-primary cursor-pointer ml-2">Register</span>
          </p>
        )}

        {mode === 'register' && (
          <p className="mt-2 text-sm text-ink-secondary">
            Already have an account? <span onClick={() => setMode('login')} className="underline underline-primary cursor-pointer ml-2">Sign In</span>
          </p>
        )}

        <LoginForm
          onSuccess={() => {
            notify('Login successful', 'success');
            navigate('/');
          }}
          onFailure={(msg) => setRegisterError ? setRegisterError(msg) : null}
        />
      </div>
    </div>
  );
};