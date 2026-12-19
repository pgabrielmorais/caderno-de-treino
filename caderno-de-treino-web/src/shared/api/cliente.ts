/**
 * Cliente HTTP: a ÚNICA parte do site que conhece o endereço da API e o token.
 *
 * Usa o openapi-fetch com os tipos gerados do Swagger (schema.d.ts): o caminho da rota, os
 * parâmetros e o corpo enviado são conferidos pelo TypeScript. Erro de digitação na rota = erro de build.
 *
 * Responsabilidades (docs/ARQUITETURA.md, seções 5 e 6):
 *  1. Colocar "Authorization: Bearer <token>" em toda requisição.
 *  2. Num 401, renovar o token UMA vez (POST /auth/refresh) e repetir a requisição original.
 *     Se várias requisições falharem juntas, todas esperam o mesmo refresh.
 *  3. Transformar qualquer erro em ErroDaApi (erros.ts).
 */
import createClient from 'openapi-fetch'
import { criarErroDaApi, erroDeConexao } from './erros'
import type { paths } from './schema'
import {
  avisarSessaoPerdida,
  limparTokens,
  obterAccessToken,
  obterRefreshToken,
  salvarTokens,
  type Tokens,
} from './tokens'

export const URL_DA_API = import.meta.env.VITE_API_URL || 'http://localhost:8080'

// ---------- Refresh do token ----------

let refreshEmAndamento: Promise<boolean> | null = null

/**
 * Troca o refresh token por tokens novos. Devolve true se deu certo.
 * Chamadas simultâneas reaproveitam a mesma Promise (o refresh token é de uso único:
 * dois refreshes paralelos com o mesmo token fariam o segundo falhar).
 */
export function renovarSessao(): Promise<boolean> {
  refreshEmAndamento ??= executarRefresh().finally(() => {
    refreshEmAndamento = null
  })
  return refreshEmAndamento
}

async function executarRefresh(): Promise<boolean> {
  const refreshToken = obterRefreshToken()
  if (!refreshToken) return false
  try {
    const resposta = await fetch(`${URL_DA_API}/api/v1/auth/refresh`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ refreshToken }),
    })
    if (!resposta.ok) {
      // Refresh token vencido, já usado ou revogado: a sessão acabou.
      limparTokens()
      return false
    }
    salvarTokens((await resposta.json()) as Tokens)
    return true
  } catch {
    // Sem conexão: não apaga o refresh token (pode dar certo quando a internet voltar).
    return false
  }
}

// ---------- fetch com token ----------

function comToken(requisicao: Request) {
  const token = obterAccessToken()
  if (token) requisicao.headers.set('Authorization', `Bearer ${token}`)
  return requisicao
}

async function enviar(requisicao: Request) {
  try {
    return await fetch(comToken(requisicao))
  } catch {
    throw erroDeConexao()
  }
}

/** Rotas de /auth (login, refresh...) não passam pelo refresh automático. */
function ehRotaDeAuth(url: string) {
  return url.includes('/api/v1/auth/')
}

export async function fetchAutenticado(requisicao: Request): Promise<Response> {
  // O corpo de uma Request só pode ser lido uma vez. Lemos para a memória e montamos uma Request
  // nova a cada envio, para poder repetir depois do refresh. (Request.clone() não serve: transforma
  // o corpo num "stream", que o navegador não consegue enviar por HTTP/1.1 — a chamada fica travada.)
  const temCorpo = requisicao.method !== 'GET' && requisicao.method !== 'HEAD'
  const corpo = temCorpo ? await requisicao.arrayBuffer() : undefined
  const montar = () =>
    new Request(requisicao.url, {
      method: requisicao.method,
      headers: new Headers(requisicao.headers),
      body: corpo && corpo.byteLength > 0 ? corpo : undefined,
      signal: requisicao.signal,
    })

  const resposta = await enviar(montar())
  if (resposta.status !== 401 || ehRotaDeAuth(requisicao.url)) return resposta

  const renovou = await renovarSessao()
  if (!renovou) {
    limparTokens()
    avisarSessaoPerdida()
    return resposta
  }
  return enviar(montar())
}

/** Cliente tipado. Ex.: api.GET('/api/v1/planos/{id}', { params: { path: { id } } }) */
export const api = createClient<paths>({ baseUrl: URL_DA_API, fetch: fetchAutenticado })

// ---------- Ajudantes usados pelos arquivos api.ts das features ----------

type Resultado = { data?: unknown; error?: unknown; response: Response }

/*
 * Por que informar o tipo <T> à mão: o Swagger da API ainda não declara a resposta 200 de várias
 * rotas (só 401/404), então o tipo de retorno gerado não é confiável. Os DTOs (components.schemas)
 * estão corretos, e é deles que vem o T. Rota, parâmetros e corpo continuam conferidos.
 */

/** Espera a resposta; se for erro, lança ErroDaApi; senão devolve o corpo como T. */
export async function dados<T>(chamada: Promise<Resultado>): Promise<T> {
  const { data, error, response } = await chamada
  if (!response.ok) throw criarErroDaApi(response, error)
  return data as T
}

/** Igual a dados(), mas 204 (No Content) vira null. Ex.: GET /sessoes/em-andamento sem treino aberto. */
export async function dadosOuNulo<T>(chamada: Promise<Resultado>): Promise<T | null> {
  const { data, error, response } = await chamada
  if (!response.ok) throw criarErroDaApi(response, error)
  return response.status === 204 ? null : (data as T)
}

/** Para rotas que não devolvem corpo (204). */
export async function semConteudo(chamada: Promise<Resultado>): Promise<void> {
  const { error, response } = await chamada
  if (!response.ok) throw criarErroDaApi(response, error)
}
