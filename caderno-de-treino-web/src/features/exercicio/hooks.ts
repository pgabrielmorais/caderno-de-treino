/** Hooks do TanStack Query do catálogo. Chaves de cache começam com 'exercicios'. */
import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  atualizarExercicio,
  buscarExercicio,
  buscarUltimaExecucao,
  criarExercicio,
  desativarExercicio,
  listarExercicios,
  type ExercicioRequest,
  type FiltrosExercicios,
} from './api'

export const chavesExercicio = {
  todos: ['exercicios'] as const,
  lista: (filtros: FiltrosExercicios) => ['exercicios', 'lista', filtros] as const,
  detalhe: (id: string) => ['exercicios', 'detalhe', id] as const,
  ultimaExecucao: (id: string) => ['exercicios', 'ultima-execucao', id] as const,
}

export function useExercicios(filtros: FiltrosExercicios) {
  return useQuery({
    queryKey: chavesExercicio.lista(filtros),
    queryFn: () => listarExercicios(filtros),
    // Ao trocar filtro/página, mantém a lista anterior na tela até a nova chegar (sem "piscar").
    placeholderData: keepPreviousData,
  })
}

export function useExercicio(id: string) {
  return useQuery({ queryKey: chavesExercicio.detalhe(id), queryFn: () => buscarExercicio(id) })
}

export function useUltimaExecucao(id: string, habilitado = true) {
  return useQuery({
    queryKey: chavesExercicio.ultimaExecucao(id),
    queryFn: () => buscarUltimaExecucao(id),
    enabled: habilitado,
  })
}

export function useSalvarExercicio() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, corpo, novo }: { id: string; corpo: ExercicioRequest; novo: boolean }) =>
      novo ? criarExercicio(corpo) : atualizarExercicio(id, corpo),
    // Depois de salvar, tudo que começa com 'exercicios' é recarregado (lista e detalhe).
    onSuccess: () => queryClient.invalidateQueries({ queryKey: chavesExercicio.todos }),
  })
}

export function useDesativarExercicio() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: desativarExercicio,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: chavesExercicio.todos }),
  })
}
