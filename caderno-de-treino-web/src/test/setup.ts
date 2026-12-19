/**
 * Roda antes de cada arquivo de teste (vite.config.ts → test.setupFiles).
 * Adiciona verificações como expect(elemento).toBeInTheDocument() e limpa o DOM entre testes.
 */
import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach } from 'vitest'

afterEach(() => {
  cleanup()
  localStorage.clear()
})
