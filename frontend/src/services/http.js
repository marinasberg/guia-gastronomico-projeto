/*
 * Cliente HTTP da API REST do backend (Spring Boot). Injeta o Bearer token,
 * padroniza erros e redireciona para /login quando a sessão expira (401).
 * Toda a lógica de negócio continua no backend; aqui só há chamadas fetch.
 */
import { storage } from '../auth/storage';

async function request(method, url, { body, form } = {}) {
  const headers = {};
  const token = storage.getToken();
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  const res = await fetch(url, {
    method,
    headers,
    body: form ? form : body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (res.status === 401 && !url.startsWith('/api/auth/')) {
    storage.clear();
    window.location.assign('/login');
    throw new Error('Sessão expirada. Entre novamente.');
  }
  if (res.status === 204) return null;

  const text = await res.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    /* resposta não-JSON */
  }

  if (!res.ok) {
    const msg = data?.details?.length ? data.details.join('; ') : data?.message || `Erro ${res.status}`;
    throw new Error(msg);
  }
  return data;
}

export const http = {
  get: (url) => request('GET', url),
  post: (url, body) => request('POST', url, { body }),
  put: (url, body) => request('PUT', url, { body }),
  del: (url) => request('DELETE', url),
  postForm: (url, formData) => request('POST', url, { form: formData }),
  putForm: (url, formData) => request('PUT', url, { form: formData }),

  /* Imagens exigem o header Authorization, então são carregadas via fetch → blob URL. */
  async fetchBlobUrl(url) {
    const res = await fetch(url, { headers: { Authorization: `Bearer ${storage.getToken()}` } });
    if (!res.ok) throw new Error(`Erro ${res.status}`);
    return URL.createObjectURL(await res.blob());
  },
};
