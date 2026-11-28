/* Sessão no browser: token JWT + dados do usuário em localStorage. */
const KEY = 'pita.auth';

function read() {
  try {
    return JSON.parse(localStorage.getItem(KEY)) || null;
  } catch {
    return null;
  }
}

export const storage = {
  save(authResponse) {
    localStorage.setItem(KEY, JSON.stringify(authResponse));
  },
  clear() {
    localStorage.removeItem(KEY);
  },
  /* Devolve a sessão só se o token ainda não expirou. */
  load() {
    const d = read();
    if (!d) return null;
    if (d.expiresAt && new Date(d.expiresAt) <= new Date()) {
      storage.clear();
      return null;
    }
    return d;
  },
  getToken() {
    return storage.load()?.token ?? null;
  },
};
