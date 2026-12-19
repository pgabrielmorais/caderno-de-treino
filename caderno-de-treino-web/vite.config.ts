/// <reference types="vitest/config" />
import { fileURLToPath, URL } from 'node:url'
import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  // tailwindcss(): lê as classes usadas nos componentes (className="flex gap-2") e gera só o CSS necessário.
  plugins: [react(), tailwindcss()],
  resolve: {
    // "@/..." aponta para "src/...": import { App } from '@/app/App' em vez de '../../app/App'.
    // O mesmo atalho está no tsconfig.app.json ("paths"), para o TypeScript e o editor entenderem.
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    // A API só aceita chamadas do navegador vindas desta porta (CORS em application.properties).
    // strictPort: se a 5173 estiver ocupada, falha em vez de subir em outra porta "escondido".
    port: 5173,
    strictPort: true,
  },
  build: {
    rolldownOptions: {
      output: {
        // Separa as bibliotecas grandes em arquivos próprios: o navegador baixa em paralelo e
        // guarda em cache — um deploy que só muda o nosso código não obriga a baixar tudo de novo.
        codeSplitting: {
          groups: [
            { name: 'graficos', test: /node_modules[\\/](recharts|d3-|victory-vendor|es-toolkit)/ },
            { name: 'react', test: /node_modules[\\/](react|react-dom|react-router|scheduler)[\\/]/ },
            { name: 'bibliotecas', test: /node_modules[\\/]/ },
          ],
        },
      },
    },
  },
  // Configuração do Vitest (pnpm test). jsdom = um "navegador de mentira" para testar componentes.
  test: {
    environment: 'jsdom',
    setupFiles: ['./src/test/setup.ts'],
    css: false,
  },
})
