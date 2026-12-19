/** Hooks dos lembretes e preferências. Chaves sob ['notificacoes']. */
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  atualizarLembrete,
  buscarPreferencias,
  criarLembrete,
  excluirLembrete,
  listarLembretes,
  salvarPreferencias,
  type LembreteRequest,
} from './api'

const CHAVE_LEMBRETES = ['notificacoes', 'lembretes'] as const
const CHAVE_PREFERENCIAS = ['notificacoes', 'preferencias'] as const

export function useLembretes() {
  return useQuery({ queryKey: CHAVE_LEMBRETES, queryFn: listarLembretes })
}

export function useSalvarLembrete() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, corpo }: { id?: string; corpo: LembreteRequest }) => (id ? atualizarLembrete(id, corpo) : criarLembrete(corpo)),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: CHAVE_LEMBRETES }),
  })
}

export function useExcluirLembrete() {
  const queryClient = useQueryClient()
  return useMutation({ mutationFn: excluirLembrete, onSuccess: () => queryClient.invalidateQueries({ queryKey: CHAVE_LEMBRETES }) })
}

export function usePreferencias() {
  return useQuery({ queryKey: CHAVE_PREFERENCIAS, queryFn: buscarPreferencias })
}

export function useSalvarPreferencias() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: salvarPreferencias,
    onSuccess: (preferencias) => queryClient.setQueryData(CHAVE_PREFERENCIAS, preferencias),
  })
}
