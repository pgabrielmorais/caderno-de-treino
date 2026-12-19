/** Hooks do TanStack Query dos planos. */
import { useMutation, useQuery, useQueryClient, type QueryClient } from '@tanstack/react-query'
import {
  ativarPlano,
  atualizarPlano,
  buscarPlano,
  buscarPlanoAtivo,
  criarPlano,
  excluirPlano,
  listarPlanos,
  type PlanoRequest,
} from './api'

export const chavesPlano = {
  todos: ['planos'] as const,
  lista: ['planos', 'lista'] as const,
  ativo: ['planos', 'ativo'] as const,
  detalhe: (id: string) => ['planos', 'detalhe', id] as const,
}

/** Mudou um plano: recarrega os planos e o "treino do dia" (que depende do plano ativo). */
function invalidar(queryClient: QueryClient) {
  return Promise.all([
    queryClient.invalidateQueries({ queryKey: chavesPlano.todos }),
    queryClient.invalidateQueries({ queryKey: ['treino-do-dia'] }),
  ])
}

export function usePlanos() {
  return useQuery({ queryKey: chavesPlano.lista, queryFn: listarPlanos })
}

export function usePlanoAtivo() {
  return useQuery({ queryKey: chavesPlano.ativo, queryFn: buscarPlanoAtivo })
}

export function usePlano(id: string) {
  return useQuery({ queryKey: chavesPlano.detalhe(id), queryFn: () => buscarPlano(id) })
}

export function useSalvarPlano() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ corpo, novo }: { corpo: PlanoRequest; novo: boolean }) =>
      novo ? criarPlano(corpo) : atualizarPlano(corpo.id!, corpo),
    onSuccess: () => invalidar(queryClient),
  })
}

export function useAtivarPlano() {
  const queryClient = useQueryClient()
  return useMutation({ mutationFn: ativarPlano, onSuccess: () => invalidar(queryClient) })
}

export function useExcluirPlano() {
  const queryClient = useQueryClient()
  return useMutation({ mutationFn: excluirPlano, onSuccess: () => invalidar(queryClient) })
}
