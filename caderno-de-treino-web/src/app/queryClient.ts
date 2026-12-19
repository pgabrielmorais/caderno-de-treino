import { QueryClient } from '@tanstack/react-query'
import { ErroDaApi } from '@/shared/api'

/**
 * Cache dos dados da API (TanStack Query), compartilhado pelo site inteiro.
 * - staleTime 30 s: dados buscados há menos de 30 s são reaproveitados sem nova chamada.
 * - retry: tenta de novo só em falha de rede/servidor (5xx). Erros 4xx (404, 422...) não mudam
 *   tentando de novo, então aparecem na hora.
 */
export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 30_000,
      refetchOnWindowFocus: false,
      retry: (falhas, erro) => {
        if (erro instanceof ErroDaApi && erro.status >= 400 && erro.status < 500) return false
        return falhas < 2
      },
    },
  },
})
