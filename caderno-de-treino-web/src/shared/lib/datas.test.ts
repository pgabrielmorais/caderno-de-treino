import { describe, expect, it } from 'vitest'
import { formatarData, formatarDuracao, formatarSegundos } from './datas'

describe('datas', () => {
  it('formata data sem hora sem mudar de dia por causa do fuso', () => {
    expect(formatarData('2026-12-07')).toBe('07/12/2026')
  })

  it('formata duração em minutos', () => {
    expect(formatarDuracao(40)).toBe('40 min')
    expect(formatarDuracao(75)).toBe('1h15')
  })

  it('formata segundos como m:ss', () => {
    expect(formatarSegundos(90)).toBe('1:30')
  })
})
