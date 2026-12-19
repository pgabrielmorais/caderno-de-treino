import { describe, expect, it } from 'vitest'
import '@/shared/lib/validacao'
import { novaPrescricao, paraPlanoRequest, schemaPlano, valoresIniciaisPlano } from './schemas'

function formValido() {
  const form = valoresIniciaisPlano(undefined, 'KG')
  form.nome = 'Hipertrofia ABC'
  form.divisoes[0].exercicios.push({ ...novaPrescricao({ id: 'ex-1', nome: 'Supino' }), carga: '80' })
  return form
}

describe('schema do plano', () => {
  it('aceita um plano válido e converte os textos dos campos em números', () => {
    const resultado = schemaPlano.safeParse(formValido())
    expect(resultado.success).toBe(true)
    expect(resultado.data?.divisoes[0].exercicios[0].carga).toBe(80)
    expect(resultado.data?.divisoes[0].exercicios[0].rirAlvo).toBeUndefined()
  })

  it('recusa reps máximas menores que as mínimas', () => {
    const form = formValido()
    form.divisoes[0].exercicios[0].repsMax = 5
    const resultado = schemaPlano.safeParse(form)
    expect(resultado.error?.issues[0].path).toEqual(['divisoes', 0, 'exercicios', 0, 'repsMax'])
  })

  it('exige pelo menos um exercício na divisão', () => {
    const form = valoresIniciaisPlano(undefined, 'KG')
    form.nome = 'Vazio'
    expect(schemaPlano.safeParse(form).success).toBe(false)
  })

  it('envia a carga em kg quando o usuário usa libras', () => {
    const form = formValido()
    form.divisoes[0].exercicios[0].carga = '220.5'
    const corpo = paraPlanoRequest(schemaPlano.parse(form), 'plano-1', 'LB')
    expect(corpo.divisoes[0].exercicios[0].cargaKg).toBe(100.02)
    expect(corpo.dataInicio).toBeUndefined()
  })
})
