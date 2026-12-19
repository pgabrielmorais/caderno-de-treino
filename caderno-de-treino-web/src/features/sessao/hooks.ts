/** Hooks do TanStack Query de treinos. O treino aberto fica na chave ['sessoes', 'em-andamento']. */
import { keepPreviousData, useMutation, useQuery, useQueryClient, type QueryClient } from '@tanstack/react-query'
import {
  buscarSessao,
  buscarSessaoEmAndamento,
  corrigirSerie,
  excluirSessao,
  finalizarSessao,
  iniciarSessao,
  listarSessoes,
  registrarSerie,
  removerSerie,
  type CorrecaoSerie,
  type FiltrosHistorico,
  type Sessao,
  type SerieRequest,
} from './api'

export const chavesSessao = {
  todas: ['sessoes'] as const,
  emAndamento: ['sessoes', 'em-andamento'] as const,
  lista: (filtros: FiltrosHistorico) => ['sessoes', 'lista', filtros] as const,
  detalhe: (id: string) => ['sessoes', 'detalhe', id] as const,
}

export function useSessaoEmAndamento() {
  return useQuery({ queryKey: chavesSessao.emAndamento, queryFn: buscarSessaoEmAndamento })
}

export function useSessao(id: string) {
  return useQuery({ queryKey: chavesSessao.detalhe(id), queryFn: () => buscarSessao(id) })
}

export function useSessoes(filtros: FiltrosHistorico) {
  return useQuery({ queryKey: chavesSessao.lista(filtros), queryFn: () => listarSessoes(filtros), placeholderData: keepPreviousData })
}

/** Treino terminou ou sumiu: recarrega tudo que depende dele (Hoje, histórico, estatísticas...). */
function invalidarTudo(queryClient: QueryClient) {
  return Promise.all(
    [['sessoes'], ['treino-do-dia'], ['estatisticas'], ['exercicios', 'ultima-execucao']].map((queryKey) =>
      queryClient.invalidateQueries({ queryKey }),
    ),
  )
}

export function useIniciarSessao() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: iniciarSessao,
    onSuccess: (sessao) => {
      queryClient.setQueryData(chavesSessao.emAndamento, sessao)
      return queryClient.invalidateQueries({ queryKey: ['treino-do-dia'] })
    },
  })
}

/** Séries: a API devolve o treino atualizado, que vai direto para o cache (tela atualiza na hora). */
function useAlterarTreino<V>(executar: (variaveis: V) => Promise<Sessao>) {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: executar,
    onSuccess: (sessao) => {
      queryClient.setQueryData(chavesSessao.emAndamento, sessao)
      if (sessao.id) queryClient.setQueryData(chavesSessao.detalhe(sessao.id), sessao)
    },
  })
}

export function useRegistrarSerie() {
  return useAlterarTreino(({ sessaoId, corpo }: { sessaoId: string; corpo: SerieRequest }) => registrarSerie(sessaoId, corpo))
}

export function useCorrigirSerie() {
  return useAlterarTreino(({ sessaoId, serieId, corpo }: { sessaoId: string; serieId: string; corpo: CorrecaoSerie }) =>
    corrigirSerie(sessaoId, serieId, corpo),
  )
}

export function useRemoverSerie() {
  return useAlterarTreino(({ sessaoId, serieId }: { sessaoId: string; serieId: string }) => removerSerie(sessaoId, serieId))
}

export function useFinalizarSessao() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ id, rpeSessao, observacao }: { id: string; rpeSessao?: number; observacao?: string }) =>
      finalizarSessao(id, { rpeSessao, observacao }),
    onSuccess: (sessao) => {
      if (sessao.id) queryClient.setQueryData(chavesSessao.detalhe(sessao.id), sessao)
      // Sem "await": a tela navega para o resumo logo, e os dados se atualizam em segundo plano.
      // (O "em andamento" também é recarregado aqui: a API passa a responder 204.)
      void invalidarTudo(queryClient)
    },
  })
}

export function useExcluirSessao() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: excluirSessao,
    onSuccess: (_vazio, id) => {
      queryClient.removeQueries({ queryKey: chavesSessao.detalhe(id) })
      return invalidarTudo(queryClient)
    },
  })
}
