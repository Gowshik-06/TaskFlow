import { createContext, useContext, useState, ReactNode } from 'react';
import { authService } from '../services/authService';

type AuthContextValue = {
  user: import('../types/user').User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (email: string, password: string, fullName: string) => Promise<void>;
  register: (email: string, password: string, fullName: string) => Promise<void>;
  refreshToken: (refreshToken: string) => Promise<any>;
  logout: () => Promise<void>;
  reloadUser: () => Promise<void>;
};

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export const AuthProvider = ({ children }: { children: ReactNode }) => {
  const [user, setUser] = useState<import('../types/user').User | null>(null);
  const [isAuthenticated, setIsAuthenticated] = useState<boolean>(false);
  const [isLoading, setIsLoading] = useState<boolean>(true);

  const login = async (email: string, password: string, fullName: string) => {
    setIsLoading(true);
    try {
      const response = await authService.login({ email, password, fullName });
      setUser(response.user);
      setIsAuthenticated(true);
    } catch (error) {
      setIsAuthenticated(false);
      setUser(null);
      throw error;
    } finally {
      setIsLoading(false);
    }
  };

  const register = async (email: string, password: string, fullName: string) => {
    setIsLoading(true);
    try {
      await authService.register({ email, password, fullName });
    } catch (error) {
      throw error;
    } finally {
      setIsLoading(false);
    }
  };

  const refreshToken = async (refreshToken: string) => {
    const response: any = await authService.refreshToken(refreshToken);
    setUser(response.user);
    setIsAuthenticated(true);
    return response;
  };

  const logout = async () => {
    setIsLoading(true);
    try {
      await authService.logout();
      setUser(null);
      setIsAuthenticated(false);
    } catch (error) {
      setUser(null);
      setIsAuthenticated(false);
    } finally {
      setIsLoading(false);
    }
  };

  const reloadUser = async () => {
    const currentUser = await authService.getCurrentUser();
    setUser(currentUser);
    setIsAuthenticated(!!currentUser);
  };

  const value: AuthContextValue = {
    user,
    isAuthenticated,
    isLoading,
    login,
    register,
    refreshToken,
    logout,
    reloadUser,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = (): AuthContextValue => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};