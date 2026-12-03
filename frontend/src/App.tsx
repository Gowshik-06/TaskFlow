import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { BrowserRouter, RouterProvider } from 'react-router-dom';
import { useAuth } from './contexts/AuthContext';
import { router } from './routes';

function App() {
  const { user, isAuthenticated, isLoading } = useAuth();
  const navigate = useNavigate();

  // After auth state is loaded, redirect if needed
  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      const path = window.location.pathname;
      if (path !== '/login' && path !== '/register') {
        navigate('/login');
      }
    }
    if (!isLoading && isAuthenticated) {
      navigate('/');
    }
  }, [isAuthenticated, isLoading, navigate]);

  // Set the user display name in the header
  useEffect(() => {
    const displayEl = document.getElementById('userDisplay') as HTMLSpanElement | null;
    if (displayEl && user?.fullName) {
      displayEl.textContent = user.fullName;
    } else if (displayEl) {
      displayEl.textContent = user?.email?.split('@')[0] || '';
    }
  }, [user]);

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <span className="text-ink-secondary">Loading...</span>
      </div>
    );
  }

  return (
    <BrowserRouter>
      <RouterProvider router={router} />
    </BrowserRouter>
  );
}

export default App;