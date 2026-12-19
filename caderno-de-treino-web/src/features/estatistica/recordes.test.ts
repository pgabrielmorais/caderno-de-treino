import { describe, expect, it } from 'vitest'
import { agruparRecordes } from './recordes'

describe('agruparRecordes', () => {
  it('junta os tipos de recorde de cada exercício e ordena por nome', () => {
    const grupos = agruparRecordes([
      { exercicioId: 's', exercicioNome: 'Supino', tipo: 'CARGA_MAXIMA', valor: 80 },
      { exercicioId: 'a', exercicioNome: 'Agachamento', tipo: 'CARGA_MAXIMA', valor: 100 },
      { exercicioId: 's', exercicioNome: 'Supino', tipo: 'REPS_MAXIMAS', valor: 12 },
    ])
    expect(grupos.map((g) => g.exercicioNome)).toEqual(['Agachamento', 'Supino'])
    expect(grupos[1].porTipo.REPS_MAXIMAS?.valor).toBe(12)
  })
})
