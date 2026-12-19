import { describe, expect, it, vi } from 'vitest'
import { ErroDaApi } from '@/shared/api'
import { aplicarErrosDaApi, caminhoDaApiParaFormulario } from './formulario'

describe('erros da API no formulário', () => {
  it('converte colchetes da API em pontos do React Hook Form', () => {
    expect(caminhoDaApiParaFormulario('divisoes[0].exercicios[12].repsMax')).toBe('divisoes.0.exercicios.12.repsMax')
  })

  it('chama setError para cada campo', () => {
    const setError = vi.fn()
    const erro = new ErroDaApi({ status: 400, titulo: 'Dados inválidos', erros: { nome: 'obrigatório' } })
    expect(aplicarErrosDaApi(erro, setError)).toBe(true)
    expect(setError).toHaveBeenCalledWith('nome', { type: 'api', message: 'obrigatório' })
  })

  it('ignora erros que não são da API', () => {
    expect(aplicarErrosDaApi(new Error('x'), vi.fn())).toBe(false)
  })
})
