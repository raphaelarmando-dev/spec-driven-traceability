import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  test: {
    // DOM simulado para testar componentes
    environment: 'jsdom',
    setupFiles: ['./src/test/setup.ts'],
    // CSS importado como texto (?raw) chega inteiro; o resto do CSS segue ignorado
    css: { include: [/\.css\?raw$/] },
  },
})
