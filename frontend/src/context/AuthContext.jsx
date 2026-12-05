import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import * as authApi from '../api/authApi.js';

const AuthContext = createContext(null);

/** Holds the logged-in user ({ email, name, picture, role }) for the whole app. */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      setUser(await authApi.getCurrentUser());
    } catch (e) {
      setUser(null);
      if (e.status !== 401) setError(e.message); // 401 just means "not logged in"
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    refresh();
  }, [refresh]);

  const logout = useCallback(async () => {
    try {
      await authApi.logout();
    } finally {
      setUser(null);
    }
  }, []);

  const value = {
    user,
    loading,
    error,
    isAdmin: user?.role === 'ADMIN',
    refresh,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
