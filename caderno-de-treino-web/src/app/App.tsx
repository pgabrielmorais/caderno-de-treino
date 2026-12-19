/**
 * Componente raiz: envolve o site com os "provedores" que valem para todas as páginas
 * (docs/ARQUITETURA.md, seção 4):
 *  - QueryClientProvider: cache dos dados da API (TanStack Query);
 *  - ProvedorDeSessao: se o usuário está logado (precisa do cache para limpá-lo ao sair);
 *  - RouterProvider: mostra a página do endereço atual.
 */
import { QueryClientProvider } from '@tanstack/react-query'
import { RouterProvider } from 'react-router'
import { ProvedorDeSessao } from '@/features/auth'
import { queryClient } from './queryClient'
import { roteador } from './rotas'

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <ProvedorDeSessao>
        <RouterProvider router={roteador} />
      </ProvedorDeSessao>
    </QueryClientProvider>
  )
}
