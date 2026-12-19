/**
 * Monta a lista de exercícios da tela "Treino em andamento", juntando três fontes:
 *  1. os exercícios prescritos da divisão do plano (na ordem do plano);
 *  2. exercícios que já têm séries mas não estão no plano (treino livre ou extra);
 *  3. exercícios extras que a pessoa acabou de adicionar (ainda sem séries).
 * É uma função pura (sem React), por isso tem teste próprio.
 */
import type { Esquemas } from '@/shared/api'
import type { Serie } from './api'

export type Prescricao = Esquemas['PrescricaoResponse']
export type Sugestao = Esquemas['SugestaoCargaResponse']

export type ExercicioDoTreino = {
  /** Chave única na tela: id da prescrição ou do exercício. */
  chave: string
  exercicioId: string
  nome: string
  prescricao?: Prescricao
  sugestao?: Sugestao
  series: Serie[]
}

export function montarExerciciosDoTreino(
  series: Serie[],
  prescricoes: Prescricao[] = [],
  sugestoes: Sugestao[] = [],
  extras: { id: string; nome: string }[] = [],
): ExercicioDoTreino[] {
  const resultado: ExercicioDoTreino[] = prescricoes.map((p) => ({
    chave: p.id!,
    exercicioId: p.exercicioId!,
    nome: p.exercicioNome ?? '',
    prescricao: p,
    sugestao: sugestoes.find((s) => s.exercicioPrescritoId === p.id),
    series: series.filter((s) => s.exercicioPrescritoId === p.id),
  }))
  const idsPrescritos = new Set(prescricoes.map((p) => p.id))

  for (const serie of series) {
    if (serie.exercicioPrescritoId && idsPrescritos.has(serie.exercicioPrescritoId)) continue
    let item = resultado.find((r) => !r.prescricao && r.exercicioId === serie.exercicioId)
    if (!item) {
      item = { chave: serie.exercicioId!, exercicioId: serie.exercicioId!, nome: serie.exercicioNome ?? '', series: [] }
      resultado.push(item)
    }
    item.series.push(serie)
  }

  for (const extra of extras) {
    if (!resultado.some((r) => !r.prescricao && r.exercicioId === extra.id)) {
      resultado.push({ chave: extra.id, exercicioId: extra.id, nome: extra.nome, series: [] })
    }
  }
  for (const item of resultado) item.series.sort((a, b) => (a.numero ?? 0) - (b.numero ?? 0))
  return resultado
}
