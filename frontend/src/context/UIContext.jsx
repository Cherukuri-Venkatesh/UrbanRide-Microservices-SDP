import React, { createContext, useContext, useState, useEffect } from 'react';
import { checkGatewayHealth, getApiUrl, setApiUrl, isForceMock, setForceMock } from '../api/client';

const UIContext = createContext();

export const UIProvider = ({ children }) => {
  const [toasts, setToasts] = useState([]);
  const [gatewayOnline, setGatewayOnline] = useState(false);
  const [checkingGateway, setCheckingGateway] = useState(true);
  const [showBackendModal, setShowBackendModal] = useState(false);
  const [showAuthModal, setShowAuthModal] = useState(false);
  const [authMode, setAuthMode] = useState('login'); // 'login' | 'register'
  const [ratingModalRide, setRatingModalRide] = useState(null);

  const addToast = (message, type = 'info', duration = 3500) => {
    const id = Date.now() + Math.random();
    setToasts(prev => [...prev, { id, message, type }]);
    setTimeout(() => {
      setToasts(prev => prev.filter(t => t.id !== id));
    }, duration);
  };

  const removeToast = (id) => {
    setToasts(prev => prev.filter(t => t.id !== id));
  };

  const pingGateway = async () => {
    setCheckingGateway(true);
    const online = await checkGatewayHealth();
    setGatewayOnline(online);
    setCheckingGateway(false);
    return online;
  };

  // Initial and periodic ping
  useEffect(() => {
    pingGateway();
    const interval = setInterval(pingGateway, 15000);
    return () => clearInterval(interval);
  }, []);

  return (
    <UIContext.Provider
      value={{
        toasts,
        addToast,
        removeToast,
        gatewayOnline,
        checkingGateway,
        pingGateway,
        showBackendModal,
        setShowBackendModal,
        showAuthModal,
        setShowAuthModal,
        authMode,
        setAuthMode,
        ratingModalRide,
        setRatingModalRide,
        apiUrl: getApiUrl(),
        updateApiUrl: (url) => {
          setApiUrl(url);
          pingGateway();
        },
        forceMock: isForceMock(),
        updateForceMock: (val) => {
          setForceMock(val);
          pingGateway();
        }
      }}
    >
      {children}
    </UIContext.Provider>
  );
};

export const useUI = () => useContext(UIContext);
