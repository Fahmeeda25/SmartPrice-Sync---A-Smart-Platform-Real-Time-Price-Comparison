import { createContext, useContext, useEffect, useState } from 'react';
import { notificationApi } from '../services/api';
import { useAuth } from './AuthContext';

const NotificationContext = createContext(null);

export function NotificationProvider({ children }) {
  const { user } = useAuth();
  const [notifications, setNotifications] = useState([]);

  useEffect(() => {
    if (user) {
      refreshNotifications();
    } else {
      setNotifications([]);
    }
  }, [user]);

  const refreshNotifications = async () => {
    if (!user) return;
    const { data } = await notificationApi.getNotifications();
    setNotifications(data);
  };

  const markRead = async (notificationId) => {
    await notificationApi.markRead(notificationId);
    await refreshNotifications();
  };

  return (
    <NotificationContext.Provider value={{ notifications, refreshNotifications, markRead }}>
      {children}
    </NotificationContext.Provider>
  );
}

export function useNotifications() {
  return useContext(NotificationContext);
}
