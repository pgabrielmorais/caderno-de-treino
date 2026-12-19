/** Chamadas à API de planos de treino. */
import { api, dados, dadosOuNulo, semConteudo, type Esquemas } from '@/shared/api'

export type Plano = Esquemas['PlanoResponse']
export type PlanoResumo = Esquemas['PlanoResumoResponse']
export type Divisao = Esquemas['DivisaoResponse']
export type Prescricao = Esquemas['PrescricaoResponse']
export type PlanoRequest = Esquemas['PlanoRequest']

export function listarPlanos() {
  return dados<PlanoResumo[]>(api.GET('/api/v1/planos'))
}

/** Plano ativo; null se nenhum estiver ativo (204). */
export function buscarPlanoAtivo() {
  return dadosOuNulo<Plano>(api.GET('/api/v1/planos/ativo'))
}

export function buscarPlano(id: string) {
  return dados<Plano>(api.GET('/api/v1/planos/{id}', { params: { path: { id } } }))
}

export function criarPlano(corpo: PlanoRequest) {
  return dados<Plano>(api.POST('/api/v1/planos', { body: corpo }))
}

/**
 * Substitui o plano inteiro. Divisões e exercícios enviados COM id são mantidos (o histórico de
 * treinos continua ligado a eles); sem id, são criados; os que não vierem, são removidos.
 * A "versao" evita sobrescrever uma alteração feita em outro lugar (409).
 */
export function atualizarPlano(id: string, corpo: PlanoRequest) {
  return dados<Plano>(api.PUT('/api/v1/planos/{id}', { params: { path: { id } }, body: corpo }))
}

export function ativarPlano(id: string) {
  return dados<Plano>(api.POST('/api/v1/planos/{id}/ativar', { params: { path: { id } } }))
}

export function excluirPlano(id: string) {
  return semConteudo(api.DELETE('/api/v1/planos/{id}', { params: { path: { id } } }))
}
