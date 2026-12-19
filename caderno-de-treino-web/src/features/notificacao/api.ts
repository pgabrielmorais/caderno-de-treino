/** Chamadas à API de lembretes de treino e do aviso de inatividade. */
import { api, dados, semConteudo, type Esquemas } from '@/shared/api'

export type Lembrete = Esquemas['LembreteResponse']
export type LembreteRequest = Esquemas['LembreteRequest']
export type Preferencias = Esquemas['PreferenciaResponse']

export function listarLembretes() {
  return dados<Lembrete[]>(api.GET('/api/v1/notificacoes/lembretes'))
}

export function criarLembrete(corpo: LembreteRequest) {
  return dados<Lembrete>(api.POST('/api/v1/notificacoes/lembretes', { body: corpo }))
}

export function atualizarLembrete(id: string, corpo: LembreteRequest) {
  return dados<Lembrete>(api.PUT('/api/v1/notificacoes/lembretes/{id}', { params: { path: { id } }, body: corpo }))
}

export function excluirLembrete(id: string) {
  return semConteudo(api.DELETE('/api/v1/notificacoes/lembretes/{id}', { params: { path: { id } } }))
}

export function buscarPreferencias() {
  return dados<Preferencias>(api.GET('/api/v1/notificacoes/preferencias'))
}

export function salvarPreferencias(corpo: Esquemas['PreferenciaRequest']) {
  return dados<Preferencias>(api.PUT('/api/v1/notificacoes/preferencias', { body: corpo }))
}
