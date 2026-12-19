/** Agrupa a lista de recordes da API por exercício (uma linha por exercício na tabela). */
import type { TipoRecorde } from '@/shared/lib/rotulos'
import type { Recorde } from './api'

export type RecordesDoExercicio = {
  exercicioId: string
  exercicioNome: string
  porTipo: Partial<Record<TipoRecorde, Recorde>>
}

export function agruparRecordes(recordes: Recorde[]): RecordesDoExercicio[] {
  const mapa = new Map<string, RecordesDoExercicio>()
  for (const r of recordes) {
    if (!r.exercicioId || !r.tipo) continue
    const item = mapa.get(r.exercicioId) ?? { exercicioId: r.exercicioId, exercicioNome: r.exercicioNome ?? '', porTipo: {} }
    item.porTipo[r.tipo] = r
    mapa.set(r.exercicioId, item)
  }
  return [...mapa.values()].sort((a, b) => a.exercicioNome.localeCompare(b.exercicioNome, 'pt-BR'))
}

/** REPS_MAXIMAS é contagem de repetições; os outros tipos são pesos (kg). */
export function ehPeso(tipo: TipoRecorde) {
  return tipo !== 'REPS_MAXIMAS'
}
