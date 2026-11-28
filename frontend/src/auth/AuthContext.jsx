/*
 * Estado global de autenticação. O usuário e o token vêm do localStorage
 * (storage.js); qualquer componente lê com useAuth().
 *
 * login/logout/updateUser usam useCallback para manter a mesma identidade entre
 * renders: páginas colocam essas funções em dependências de useEffect, e uma
 * função nova a cada render faria o efeito rodar de novo (e buscar dados em loop).
 */
import { createContext, useCallback, useContext, useState } from 'react';
import { storage } from './storage';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [session, setSession] = useState(() => storage.load());
  // Incrementa quando o usuário muda a foto: a URL é a mesma, então serve de cache-buster
  const [photoVersion, setPhotoVersion] = useState(0);

  const login = useCallback((authResponse) => {
    storage.save(authResponse);
    setSession(authResponse);
  }, []);

  const logout = useCallback(() => {
    storage.clear();
    setSession(null);
  }, []);

  /* Atualiza só os dados do usuário (nome/foto), mantendo o token. */
  const updateUser = useCallback((user) => {
    setPhotoVersion((v) => v + 1);
    setSession((s) => {
      if (!s) return s;
      const next = { ...s, user };
      storage.save(next);
      return next;
    });
  }, []);

  const user = session?.user ?? null;
  const role = user?.role;
  const value = {
    user,
    // ?v= muda a cada updateUser: a URL da foto é sempre a mesma, e sem isso o <img> não recarregaria
    photoUrl: user?.photoUrl ? `${user.photoUrl}?v=${photoVersion}` : null,
    isAuthenticated: !!session?.token,
    // MASTER também é administrador
    isAdmin: role === 'ADMIN' || role === 'MASTER',
    isMaster: role === 'MASTER',
    login,
    logout,
    updateUser,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
