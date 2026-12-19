/**
 * Onde ficam os tokens de autenticação (docs/ARQUITETURA.md, seção 6).
 *
 * - Access token (vale 15 min): só em MEMÓRIA, nesta variável. Some ao fechar/recarregar a aba.
 * - Refresh token (vale 30 dias): no localStorage, para continuar logado ao reabrir o navegador.
 *
 * Só o cliente HTTP e a feature auth usam este arquivo.
 */
const CHAVE_REFRESH = 'caderno-de-treino.refreshToken'

let accessToken: string | null = null

export type Tokens = { accessToken?: string; refreshToken?: string }

export function obterAccessToken() {
  return accessToken
}

export function obterRefreshToken() {
  return localStorage.getItem(CHAVE_REFRESH)
}

export function salvarTokens(tokens: Tokens) {
  accessToken = tokens.accessToken ?? null
  if (tokens.refreshToken) localStorage.setItem(CHAVE_REFRESH, tokens.refreshToken)
}

export function limparTokens() {
  accessToken = null
  localStorage.removeItem(CHAVE_REFRESH)
}

/*
 * "Sessão perdida": o refresh falhou e o usuário precisa entrar de novo.
 * O cliente HTTP avisa; o provedor de sessão (features/auth) escuta e manda para /entrar.
 */
const ouvintes = new Set<() => void>()

export function aoPerderSessao(ouvinte: () => void) {
  ouvintes.add(ouvinte)
  return () => {
    ouvintes.delete(ouvinte)
  }
}

export function avisarSessaoPerdida() {
  ouvintes.forEach((ouvinte) => ouvinte())
}
