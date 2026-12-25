import { createContext, useContext, useState, type ReactNode } from 'react';
import { apiFetch, setAccessToken } from '../../lib/api';

export interface UserProfile {
  id: string;
  email: string;
  fullName: string;
  defaultCurrency: string;
  aiConsentEnabled: boolean;
  notifyEmail?: boolean;
  notifyPush?: boolean;
  role?: string;
}

interface AuthContextValue {
  user: UserProfile | null;
  statusMessage: string | null;
  clearStatusMessage: () => void;
  login: (email: string, password: string) => Promise<void>;
  register: (email: string, password: string, fullName: string) => Promise<void>;
  logout: () => Promise<void>;
  refreshProfile: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserProfile | null>(null);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);

  const login = async (email: string, password: string) => {
    const res = await apiFetch<{ accessToken: string; user: UserProfile }>('/api/v1/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password, deviceLabel: navigator.userAgent.slice(0, 40) }),
    });
    if (!res?.accessToken || !res?.user) {
      throw new Error('Unexpected login response from server');
    }
    setAccessToken(res.accessToken);
    setUser(res.user);
    setStatusMessage(`Signed in as ${res.user.fullName}`);
  };

  const register = async (email: string, password: string, fullName: string) => {
    const res = await apiFetch<{ accessToken: string; user: UserProfile }>('/api/v1/auth/register', {
      method: 'POST',
      body: JSON.stringify({ email, password, fullName, deviceLabel: navigator.userAgent.slice(0, 40) }),
    });
    if (!res?.accessToken || !res?.user) {
      throw new Error('Unexpected registration response from server');
    }
    setAccessToken(res.accessToken);
    setUser(res.user);
    setStatusMessage(`Account created! Welcome to PennyWise, ${res.user.fullName}.`);
  };

  const logout = async () => {
    try {
      await apiFetch<void>('/api/v1/auth/logout', { method: 'POST' });
    } finally {
      setAccessToken(null);
      setUser(null);
      setStatusMessage(null);
    }
  };

  const refreshProfile = async () => {
    const profile = await apiFetch<UserProfile>('/api/v1/me');
    setUser(profile);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        statusMessage,
        clearStatusMessage: () => setStatusMessage(null),
        login,
        register,
        logout,
        refreshProfile,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
