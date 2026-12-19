import { afterEach, describe, expect, it, vi } from 'vitest'
import { fetchAutenticado } from './cliente'
import { aoPerderSessao, obterAccessToken, obterRefreshToken, salvarTokens } from './tokens'

const json = (corpo: unknown, status = 200) =>
  new Response(JSON.stringify(corpo), { status, headers: { 'Content-Type': 'application/json' } })

/** Simula a API: 401 com token velho, 200 com token novo; /auth/refresh devolve tokens novos. */
function simularApi(refreshOk = true) {
  const chamadas: string[] = []
  const fetchFalso = vi.fn(async (entrada: RequestInfo | URL) => {
    const req = entrada instanceof Request ? entrada : new Request(String(entrada))
    chamadas.push(req.url)
    if (req.url.endsWith('/auth/refresh')) {
      await new Promise((r) => setTimeout(r, 10))
      return refreshOk ? json({ accessToken: 'novo', refreshToken: 'refresh-2' }) : new Response(null, { status: 401 })
    }
    return req.headers.get('Authorization') === 'Bearer novo' ? json({ ok: true }) : new Response(null, { status: 401 })
  })
  vi.stubGlobal('fetch', fetchFalso)
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('fetchAutenticado', () => {
  it('renova o token no 401 e repete a requisição', async () => {
    salvarTokens({ accessToken: 'velho', refreshToken: 'refresh-1' })
    simularApi()
    const resposta = await fetchAutenticado(new Request('http://api/api/v1/planos'))
    expect(resposta.status).toBe(200)
    expect(obterAccessToken()).toBe('novo')
    expect(obterRefreshToken()).toBe('refresh-2')
  })

  it('faz um único refresh quando várias requisições falham juntas', async () => {
    salvarTokens({ accessToken: 'velho', refreshToken: 'refresh-1' })
    const chamadas = simularApi()
    const respostas = await Promise.all([
      fetchAutenticado(new Request('http://api/api/v1/planos')),
      fetchAutenticado(new Request('http://api/api/v1/sessoes')),
    ])
    expect(respostas.map((r) => r.status)).toEqual([200, 200])
    expect(chamadas.filter((url) => url.endsWith('/auth/refresh'))).toHaveLength(1)
  })

  it('avisa que a sessão acabou quando o refresh falha', async () => {
    salvarTokens({ accessToken: 'velho', refreshToken: 'refresh-1' })
    simularApi(false)
    const ouvinte = vi.fn()
    const parar = aoPerderSessao(ouvinte)
    const resposta = await fetchAutenticado(new Request('http://api/api/v1/planos'))
    parar()
    expect(resposta.status).toBe(401)
    expect(ouvinte).toHaveBeenCalledOnce()
    expect(obterRefreshToken()).toBeNull()
  })

  it('não tenta refresh em rotas de /auth (ex.: senha errada no login)', async () => {
    const chamadas = simularApi()
    const resposta = await fetchAutenticado(new Request('http://api/api/v1/auth/login', { method: 'POST' }))
    expect(resposta.status).toBe(401)
    expect(chamadas).toHaveLength(1)
  })
})
