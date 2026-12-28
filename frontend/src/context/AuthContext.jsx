import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/authApi';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('jobtrack_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('jobtrack_token'));
  const [initializing, setInitializing] = useState(true);

  const clearSession = useCallback(() => {
    localStorage.removeItem('jobtrack_token');
    localStorage.removeItem('jobtrack_user');
    setToken(null);
    setUser(null);
  }, []);

  const persistSession = useCallback((authData) => {
    localStorage.setItem('jobtrack_token', authData.accessToken);
    localStorage.setItem('jobtrack_user', JSON.stringify(authData.user));
    setToken(authData.accessToken);
    setUser(authData.user);
    return authData.user;
  }, []);

  useEffect(() => {
    const handleUnauthorized = () => clearSession();
    window.addEventListener('jobtrack:unauthorized', handleUnauthorized);
    return () => window.removeEventListener('jobtrack:unauthorized', handleUnauthorized);
  }, [clearSession]);

  useEffect(() => {
    let active = true;
    const verify = async () => {
      if (!token) {
        if (active) setInitializing(false);
        return;
      }
      try {
        const me = await authApi.me();
        if (active) {
          setUser(me);
          localStorage.setItem('jobtrack_user', JSON.stringify(me));
        }
      } catch {
        if (active) clearSession();
      } finally {
        if (active) setInitializing(false);
      }
    };
    verify();
    return () => {
      active = false;
    };
  }, [token, clearSession]);

  const login = async (credentials) => {
    const data = await authApi.login(credentials);
    return persistSession(data);
  };

  const register = async (payload) => {
    const data = await authApi.register(payload);
    return persistSession(data);
  };

  const logout = async () => {
    try {
      await authApi.logout();
    } catch {
      // Stateless token clear still completes cleanly
    } finally {
      clearSession();
    }
  };

  const refreshUser = async () => {
    const me = await authApi.me();
    setUser(me);
    localStorage.setItem('jobtrack_user', JSON.stringify(me));
    return me;
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        initializing,
        isAuthenticated: Boolean(token && user),
        login,
        register,
        logout,
        refreshUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
