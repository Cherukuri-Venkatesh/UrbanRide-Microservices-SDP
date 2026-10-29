import React, { createContext, useContext, useState, useEffect } from 'react';
import { authApi } from '../api/client';
import { getStore } from '../api/mockData';

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [currentUser, setCurrentUser] = useState(null);
  const [token, setToken] = useState(localStorage.getItem('urbanride_token'));
  const [loading, setLoading] = useState(true);

  // Initialize or restore session
  useEffect(() => {
    const initAuth = () => {
      const savedUser = localStorage.getItem('urbanride_user');
      if (savedUser) {
        try {
          setCurrentUser(JSON.parse(savedUser));
        } catch (e) {
          console.error(e);
        }
      } else {
        // Default to Passenger Demo user for frictionless first-load experience
        const store = getStore();
        const defaultPassenger = store.users.find(u => u.role === 'PASSENGER') || store.users[0];
        setCurrentUser(defaultPassenger);
        localStorage.setItem('urbanride_user', JSON.stringify(defaultPassenger));
        localStorage.setItem('urbanride_token', 'demo_passenger_token');
        setToken('demo_passenger_token');
      }
      setLoading(false);
    };

    initAuth();
  }, []);

  const login = async (email, password) => {
    setLoading(true);
    try {
      const res = await authApi.login(email, password);
      const userToken = res.token;
      let userData = res.user;

      if (!userData) {
        // If token came from real Spring Boot, extract user or fetch
        userData = { email, role: 'PASSENGER', id: 101, name: email.split('@')[0] };
      }

      setToken(userToken);
      setCurrentUser(userData);
      localStorage.setItem('urbanride_token', userToken);
      localStorage.setItem('urbanride_user', JSON.stringify(userData));
      return userData;
    } finally {
      setLoading(false);
    }
  };

  const register = async (userData) => {
    setLoading(true);
    try {
      const createdUser = await authApi.register(userData);
      // Auto-login registered user
      return await login(userData.email, userData.password);
    } finally {
      setLoading(false);
    }
  };

  const logout = () => {
    localStorage.removeItem('urbanride_token');
    localStorage.removeItem('urbanride_user');
    setToken(null);
    setCurrentUser(null);
  };

  // Instant switch for demoing between Passenger, Driver, and Admin
  const switchDemoRole = (targetRole) => {
    const store = getStore();
    let target = store.users.find(u => u.role === targetRole);
    if (!target) {
      target = {
        id: targetRole === 'ADMIN' ? 301 : targetRole === 'DRIVER' ? 201 : 101,
        name: targetRole === 'ADMIN' ? 'Fleet Admin' : targetRole === 'DRIVER' ? 'Rajesh Kumar (Pilot)' : 'Aarav (Rider)',
        email: `${targetRole.toLowerCase()}@urbanride.com`,
        role: targetRole,
      };
    }
    setCurrentUser(target);
    const mockToken = `demo_token_${target.id}_${target.role}`;
    setToken(mockToken);
    localStorage.setItem('urbanride_user', JSON.stringify(target));
    localStorage.setItem('urbanride_token', mockToken);
  };

  return (
    <AuthContext.Provider
      value={{
        currentUser,
        token,
        loading,
        login,
        register,
        logout,
        switchDemoRole,
        isPassenger: currentUser?.role === 'PASSENGER',
        isDriver: currentUser?.role === 'DRIVER',
        isAdmin: currentUser?.role === 'ADMIN',
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
