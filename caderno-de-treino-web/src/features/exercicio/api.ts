/** Chamadas à API do catálogo de exercícios. */
import { api, dados, dadosOuNulo, semConteudo, type Esquemas } from '@/shared/api'
import type { Equipamento, GrupoMuscular } from '@/shared/lib/rotulos'

export type Exercicio = Esquemas['ExercicioResponse']
export type PaginaDeExercicios = Esquemas['PaginaResponseExercicioResponse']
export type ExercicioRequest = Esquemas['ExercicioRequest']
export type UltimaExecucao = Esquemas['UltimaExecucaoResponse']

export type FiltrosExercicios = {
  q?: string
  grupo?: GrupoMuscular
  equipamento?: Equipamento
  somentePersonalizados?: boolean
  /** Página, começando em 0. */
  pagina?: number
  tamanho?: number
}

export function listarExercicios({ pagina = 0, tamanho = 20, ...filtros }: FiltrosExercicios) {
  return dados<PaginaDeExercicios>(
    api.GET('/api/v1/exercicios', {
      params: {
        query: {
          q: filtros.q || undefined,
          grupo: filtros.grupo,
          equipamento: filtros.equipamento,
          somentePersonalizados: filtros.somentePersonalizados || undefined,
          page: pagina,
          size: tamanho,
        },
      },
    }),
  )
}

export function buscarExercicio(id: string) {
  return dados<Exercicio>(api.GET('/api/v1/exercicios/{id}', { params: { path: { id } } }))
}

export function criarExercicio(corpo: ExercicioRequest) {
  return dados<Exercicio>(api.POST('/api/v1/exercicios', { body: corpo }))
}

export function atualizarExercicio(id: string, corpo: ExercicioRequest) {
  return dados<Exercicio>(api.PUT('/api/v1/exercicios/{id}', { params: { path: { id } }, body: corpo }))
}

/** Exercícios personalizados não são apagados: ficam inativos (o histórico continua apontando para eles). */
export function desativarExercicio(id: string) {
  return semConteudo(api.DELETE('/api/v1/exercicios/{id}', { params: { path: { id } } }))
}

/** Séries da última vez que o exercício foi feito. null = nunca foi feito (204). */
export function buscarUltimaExecucao(id: string) {
  return dadosOuNulo<UltimaExecucao>(api.GET('/api/v1/exercicios/{id}/ultima-execucao', { params: { path: { id } } }))
}
