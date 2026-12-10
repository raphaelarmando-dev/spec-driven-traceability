import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  // No npm run dev, a API vem do Spring Boot rodando na porta 8080
  server: { proxy: { '/api': 'http://localhost:8080' } },
  test: {
    // DOM simulado para testar componentes
    environment: 'jsdom',
    setupFiles: ['./src/test/setup.ts'],
    // CSS importado como texto (?raw) chega inteiro; o resto do CSS segue ignorado
    css: { include: [/\.css\?raw$/] },
  },
})
