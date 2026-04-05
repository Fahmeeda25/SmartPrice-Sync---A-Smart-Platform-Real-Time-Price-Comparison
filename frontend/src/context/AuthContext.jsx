import { createContext, useContext, useEffect, useState } from 'react';
import { authApi } from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('pc_user');
    return stored ? JSON.parse(stored) : null;
  });

  useEffect(() => {
    if (user) {
      localStorage.setItem('pc_user', JSON.stringify(user));
      localStorage.setItem('pc_token', user.token);
    } else {
      localStorage.removeItem('pc_user');
      localStorage.removeItem('pc_token');
    }
  }, [user]);

  const login = async (payload) => {
    const { data } = await authApi.login(payload);
    setUser(data);
    return data;
  };

  const register = async (payload) => {
    const { data } = await authApi.register(payload);
    setUser(data);
    return data;
  };

  const logout = () => setUser(null);

  return <AuthContext.Provider value={{ user, login, register, logout }}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
