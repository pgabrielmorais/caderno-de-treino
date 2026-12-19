/** Chamadas à API de treinos (sessões) e séries. */
import { api, dados, dadosOuNulo, semConteudo, type Esquemas } from '@/shared/api'
import { fusoDoNavegador } from '@/shared/lib/datas'

export type Sessao = Esquemas['SessaoResponse']
export type Serie = Esquemas['SerieResponse']
export type SessaoResumo = Esquemas['SessaoResumoResponse']
export type PaginaDeSessoes = Esquemas['PaginaResponseSessaoResumoResponse']
export type SerieRequest = Esquemas['SerieRequest']
export type CorrecaoSerie = Esquemas['CorrecaoSerieRequest']

/** 409 se já houver um treino em andamento. Sem divisaoId = treino livre. */
export function iniciarSessao(corpo: Esquemas['IniciarSessaoRequest']) {
  return dados<Sessao>(api.POST('/api/v1/sessoes', { body: corpo }))
}

/** Treino aberto agora; null se não houver (204). */
export function buscarSessaoEmAndamento() {
  return dadosOuNulo<Sessao>(api.GET('/api/v1/sessoes/em-andamento'))
}

export function buscarSessao(id: string) {
  return dados<Sessao>(api.GET('/api/v1/sessoes/{id}', { params: { path: { id } } }))
}

export type FiltrosHistorico = { de?: string; ate?: string; pagina?: number }

/** Histórico de treinos finalizados, mais recentes primeiro. */
export function listarSessoes({ de, ate, pagina = 0 }: FiltrosHistorico) {
  return dados<PaginaDeSessoes>(
    api.GET('/api/v1/sessoes', {
      params: { query: { de: de || undefined, ate: ate || undefined, fuso: fusoDoNavegador(), page: pagina, size: 20 } },
    }),
  )
}

/** As rotas de série devolvem o treino inteiro atualizado. */
export function registrarSerie(sessaoId: string, corpo: SerieRequest) {
  return dados<Sessao>(api.POST('/api/v1/sessoes/{id}/series', { params: { path: { id: sessaoId } }, body: corpo }))
}

export function corrigirSerie(sessaoId: string, serieId: string, corpo: CorrecaoSerie) {
  return dados<Sessao>(
    api.PUT('/api/v1/sessoes/{id}/series/{serieId}', { params: { path: { id: sessaoId, serieId } }, body: corpo }),
  )
}

export function removerSerie(sessaoId: string, serieId: string) {
  return dados<Sessao>(api.DELETE('/api/v1/sessoes/{id}/series/{serieId}', { params: { path: { id: sessaoId, serieId } } }))
}

export function finalizarSessao(id: string, corpo: Esquemas['FinalizarSessaoRequest']) {
  return dados<Sessao>(api.POST('/api/v1/sessoes/{id}/finalizar', { params: { path: { id } }, body: corpo }))
}

/** Exclui um treino. Num treino em andamento, é o "descartar". */
export function excluirSessao(id: string) {
  return semConteudo(api.DELETE('/api/v1/sessoes/{id}', { params: { path: { id } } }))
}
