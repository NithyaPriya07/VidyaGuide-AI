import React, { createContext, useContext, useEffect, useState, useCallback } from 'react';
import axiosClient from '../api/axiosClient';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('vidyaguide_user');
    return saved ? JSON.parse(saved) : null;
  });
  const [token, setToken] = useState(() => localStorage.getItem('vidyaguide_token'));
  const [loading, setLoading] = useState(() => Boolean(localStorage.getItem('vidyaguide_token') && !localStorage.getItem('vidyaguide_user')));

  const refreshUser = useCallback(async () => {
    const currentToken = localStorage.getItem('vidyaguide_token');
    if (!currentToken) {
      setLoading(false);
      return null;
    }
    try {
      const res = await axiosClient.get('/auth/me');
      const userData = res.data?.data;
      setUser(userData);
      localStorage.setItem('vidyaguide_user', JSON.stringify(userData));
      return userData;
    } catch {
      localStorage.removeItem('vidyaguide_token');
      localStorage.removeItem('vidyaguide_user');
      setToken(null);
      setUser(null);
      return null;
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (token) {
      refreshUser();
    } else {
      setLoading(false);
    }
  }, [token, refreshUser]);

  const saveSession = (authData) => {
    localStorage.setItem('vidyaguide_token', authData.token);
    localStorage.setItem('vidyaguide_user', JSON.stringify(authData.user));
    setToken(authData.token);
    setUser(authData.user);
  };

  const login = async (email, password) => {
    const res = await axiosClient.post('/auth/login', { email, password });
    saveSession(res.data.data);
    return res.data.data;
  };

  const register = async (payload) => {
    const res = await axiosClient.post('/auth/register', payload);
    saveSession(res.data.data);
    return res.data.data;
  };

  const logout = async () => {
    try {
      await axiosClient.post('/auth/logout');
    } catch {
      // Ignore network errors during logout
    } finally {
      localStorage.removeItem('vidyaguide_token');
      localStorage.removeItem('vidyaguide_user');
      setToken(null);
      setUser(null);
    }
  };

  return (
    <AuthContext.Provider value={{ user, token, loading, isAuthenticated: Boolean(token && user), login, register, logout, refreshUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
