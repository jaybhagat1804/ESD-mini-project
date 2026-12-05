import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// /api calls are proxied to Spring Boot, so the browser sees a single origin
// and the session + XSRF-TOKEN cookies work without CORS.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});
