import { createContext, useContext, useEffect, useState } from 'react';
import { clearSession, loadSession, saveSession } from './api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(loadSession);

  // The API layer fires this event when the token has expired.
  useEffect(() => {
    const onLogout = () => setUser(null);
    window.addEventListener('skillconnect:logout', onLogout);
    return () => window.removeEventListener('skillconnect:logout', onLogout);
  }, []);

  const signIn = (session) => {
    saveSession(session);
    setUser(session);
  };

  const signOut = () => {
    clearSession();
    setUser(null);
  };

  return <AuthContext.Provider value={{ user, signIn, signOut }}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
