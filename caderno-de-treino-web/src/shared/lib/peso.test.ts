import { describe, expect, it } from 'vitest'
import { formatarPeso, kgParaUnidade, unidadeParaKg } from './peso'

describe('peso', () => {
  it('mantém kg quando a unidade é KG', () => {
    expect(kgParaUnidade(82.5, 'KG')).toBe(82.5)
    expect(unidadeParaKg(82.5, 'KG')).toBe(82.5)
  })

  it('converte kg ↔ lb', () => {
    expect(kgParaUnidade(100, 'LB')).toBe(220.5)
    expect(unidadeParaKg(220.5, 'LB')).toBe(100.02)
  })

  it('formata com vírgula e sigla', () => {
    expect(formatarPeso(82.5)).toBe('82,5 kg')
    expect(formatarPeso(100, 'LB')).toBe('220,5 lb')
    expect(formatarPeso(undefined)).toBe('—')
  })
})
