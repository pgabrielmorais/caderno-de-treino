/**
 * Ponto de entrada: o index.html carrega este arquivo, que "monta" o React dentro da <div id="root">.
 * StrictMode é uma ajuda de desenvolvimento: roda algumas coisas duas vezes para revelar bugs
 * (não tem efeito no build de produção).
 */
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import '@/shared/lib/validacao' // configura as mensagens do Zod em português
import { App } from '@/app/App'
import './index.css'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
