import { describe, expect, it } from 'vitest'
import { criarErroDaApi, mensagemDeErro } from './erros'

describe('ErroDaApi', () => {
  it('lê o ProblemDetail da API', () => {
    const erro = criarErroDaApi(new Response(null, { status: 400 }), {
      status: 400,
      title: 'Dados inválidos',
      detail: 'Um ou mais campos são inválidos.',
      erros: { nome: 'não deve estar em branco' },
    })
    expect(erro.status).toBe(400)
    expect(erro.titulo).toBe('Dados inválidos')
    expect(erro.erros.nome).toBe('não deve estar em branco')
    expect(mensagemDeErro(erro)).toBe('Um ou mais campos são inválidos.')
  })

  it('usa o Retry-After no 429', () => {
    const resposta = new Response(null, { status: 429, headers: { 'Retry-After': '600' } })
    expect(mensagemDeErro(criarErroDaApi(resposta, ''))).toBe('Muitas tentativas. Tente de novo em 10 minutos.')
  })

  it('tem título padrão quando o corpo vem vazio', () => {
    expect(criarErroDaApi(new Response(null, { status: 404 }), '').titulo).toBe('Não encontrado')
  })
})
