import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { User, UserRole } from '../types';
import api from '../services/api';

interface AuthContextType {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (token: string, refreshToken: string, user: User) => void;
  logout: () => void;
  updateUser: (user: User) => void;
  refreshSession: () => Promise<User | null>;
  hasRole: (roles: UserRole | UserRole[]) => boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<User | null>(null);
  const [token, setToken] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);

  useEffect(() => {
    const storedToken = localStorage.getItem('society360_access_token');
    const storedUser = localStorage.getItem('society360_user');

    if (storedToken && storedUser) {
      try {
        setToken(storedToken);
        setUser(JSON.parse(storedUser));
      } catch (e) {
        localStorage.removeItem('society360_access_token');
        localStorage.removeItem('society360_user');
      }
    }
    setIsLoading(false);
  }, []);

  const login = (accessToken: string, refreshToken: string, userData: User) => {
    localStorage.setItem('society360_access_token', accessToken);
    localStorage.setItem('society360_refresh_token', refreshToken);
    localStorage.setItem('society360_user', JSON.stringify(userData));
    setToken(accessToken);
    setUser(userData);
  };

  const logout = () => {
    const refreshToken = localStorage.getItem('society360_refresh_token');
    if (refreshToken) {
      api.post('/auth/logout', { refreshToken }).catch(() => {});
    }
    localStorage.removeItem('society360_access_token');
    localStorage.removeItem('society360_refresh_token');
    localStorage.removeItem('society360_user');
    setToken(null);
    setUser(null);
  };

  const updateUser = (updatedUser: User) => {
    setUser(updatedUser);
    localStorage.setItem('society360_user', JSON.stringify(updatedUser));
  };

  const refreshSession = useCallback(async (): Promise<User | null> => {
    const storedRefreshToken = localStorage.getItem('society360_refresh_token');
    try {
      if (storedRefreshToken) {
        const res = await api.post('/auth/refresh-token', { refreshToken: storedRefreshToken });
        if (res.data?.success && res.data?.data) {
          const { accessToken, refreshToken: newRefresh, user: freshUser } = res.data.data;
          login(accessToken, newRefresh, freshUser);
          return freshUser;
        }
      }
      const meRes = await api.get('/auth/me');
      if (meRes.data?.success && meRes.data?.data) {
        updateUser(meRes.data.data);
        return meRes.data.data;
      }
    } catch {
      // Ignore if session expired
    }
    return null;
  }, []);

  const hasRole = (roles: UserRole | UserRole[]): boolean => {
    if (!user) return false;
    const roleList = Array.isArray(roles) ? roles : [roles];
    return roleList.includes(user.role);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        isAuthenticated: !!user && !!token,
        isLoading,
        login,
        logout,
        updateUser,
        refreshSession,
        hasRole,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = (): AuthContextType => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
