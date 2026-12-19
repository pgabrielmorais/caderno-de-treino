import { describe, expect, it } from 'vitest'
import { montarExerciciosDoTreino } from './exerciciosDoTreino'

const prescricoes = [
  { id: 'p1', exercicioId: 'supino', exercicioNome: 'Supino' },
  { id: 'p2', exercicioId: 'crucifixo', exercicioNome: 'Crucifixo' },
]

describe('montarExerciciosDoTreino', () => {
  it('mantém a ordem do plano e liga séries e sugestões à prescrição', () => {
    const lista = montarExerciciosDoTreino(
      [{ id: 's2', exercicioId: 'supino', exercicioPrescritoId: 'p1', numero: 2 }, { id: 's1', exercicioId: 'supino', exercicioPrescritoId: 'p1', numero: 1 }],
      prescricoes,
      [{ exercicioPrescritoId: 'p2', cargaKg: 20 }],
    )
    expect(lista.map((e) => e.nome)).toEqual(['Supino', 'Crucifixo'])
    expect(lista[0].series.map((s) => s.id)).toEqual(['s1', 's2'])
    expect(lista[1].sugestao?.cargaKg).toBe(20)
  })

  it('agrupa séries fora do plano por exercício e inclui extras sem séries', () => {
    const lista = montarExerciciosDoTreino(
      [
        { id: 'a', exercicioId: 'rosca', exercicioNome: 'Rosca', numero: 1 },
        { id: 'b', exercicioId: 'rosca', exercicioNome: 'Rosca', numero: 2 },
      ],
      [],
      [],
      [{ id: 'rosca', nome: 'Rosca' }, { id: 'triceps', nome: 'Tríceps' }],
    )
    expect(lista.map((e) => [e.nome, e.series.length])).toEqual([
      ['Rosca', 2],
      ['Tríceps', 0],
    ])
  })
})
