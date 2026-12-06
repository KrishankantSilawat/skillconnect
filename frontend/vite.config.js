import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The browser talks to one origin (5173). Vite forwards each API path to the right service.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api/auth': 'http://localhost:8083',
      '/api/courses': 'http://localhost:8081',
      '/api/enrollments': 'http://localhost:8082',
    },
  },
});
