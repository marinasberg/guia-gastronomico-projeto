import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Em desenvolvimento (npm run dev) o Vite serve o React em :5173 e apenas
// REPASSA as chamadas /api para o backend Spring Boot (padrão: a porta APP_PORT
// do docker-compose). Nenhuma rota é implementada aqui. Em produção o Vite não
// existe: o build é embutido no jar e o Spring serve tudo (ver Dockerfile).
const apiTarget = process.env.API_URL || 'http://localhost:8083';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': apiTarget,
    },
  },
});
