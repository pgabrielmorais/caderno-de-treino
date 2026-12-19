import { useQuery } from '@tanstack/react-query'
import { buscarTreinoDoDia } from './api'

/** Chave ['treino-do-dia', divisaoId]: planos e treinos invalidam ['treino-do-dia'] ao mudar. */
export function useTreinoDoDia(divisaoId?: string, habilitado = true) {
  return useQuery({
    queryKey: ['treino-do-dia', divisaoId ?? null],
    queryFn: () => buscarTreinoDoDia(divisaoId),
    enabled: habilitado,
  })
}
