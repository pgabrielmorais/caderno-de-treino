/** Chamadas à API de estatísticas (recordes, volume, frequência, evolução). */
import { api, dados, type Esquemas } from '@/shared/api'
import { fusoDoNavegador } from '@/shared/lib/datas'

export type Recorde = Esquemas['RecordeResponse']
export type SemanaVolume = Esquemas['SemanaVolumeResponse']
export type Frequencia = Esquemas['FrequenciaResponse']
export type PontoEvolucao = Esquemas['EvolucaoPontoResponse']

export function listarRecordes() {
  return dados<Recorde[]>(api.GET('/api/v1/estatisticas/recordes'))
}

/** Recordes batidos num treino específico (resumo depois de finalizar). */
export function listarRecordesDaSessao(sessaoId: string) {
  return dados<Recorde[]>(api.GET('/api/v1/estatisticas/recordes/sessao/{sessaoId}', { params: { path: { sessaoId } } }))
}

export function buscarVolumeSemanal(semanas: number) {
  return dados<SemanaVolume[]>(
    api.GET('/api/v1/estatisticas/volume-semanal', { params: { query: { semanas, fuso: fusoDoNavegador() } } }),
  )
}

export function buscarFrequencia(dias: number) {
  return dados<Frequencia>(api.GET('/api/v1/estatisticas/frequencia', { params: { query: { dias, fuso: fusoDoNavegador() } } }))
}

export function buscarEvolucao(exercicioId: string) {
  return dados<PontoEvolucao[]>(
    api.GET('/api/v1/estatisticas/exercicios/{exercicioId}/evolucao', {
      params: { path: { exercicioId }, query: { fuso: fusoDoNavegador() } },
    }),
  )
}
