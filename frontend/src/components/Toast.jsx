import { createContext, useCallback, useContext, useState } from 'react';

const ToastContext = createContext(() => {});

/*
 * Mensagens rápidas no canto da tela. Uso: const toast = useToast(); toast('Salvo!'); toast(msg, true) para erro.
 * useCallback mantém a identidade de `toast` estável, pois as páginas a colocam em dependências de useEffect.
 */
export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([]);

  const toast = useCallback((message, isError = false) => {
    const id = Date.now() + Math.random();
    setToasts((t) => [...t, { id, message, isError }]);
    setTimeout(() => setToasts((t) => t.filter((x) => x.id !== id)), 3500);
  }, []);

  return (
    <ToastContext.Provider value={toast}>
      {children}
      {toasts.map((t) => (
        <div key={t.id} className={`toast${t.isError ? ' toast-error' : ''}`}>
          {t.message}
        </div>
      ))}
    </ToastContext.Provider>
  );
}

export function useToast() {
  return useContext(ToastContext);
}
