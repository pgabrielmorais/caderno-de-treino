/** Chamadas à API da feature auth. Uma função por rota (docs/ESTRUTURA-DE-PASTAS.md, seção 3). */
import { api, dados, semConteudo, type Esquemas } from '@/shared/api'

export type Tokens = Esquemas['TokenResponse']

export function entrar(corpo: Esquemas['LoginRequest']) {
  return dados<Tokens>(api.POST('/api/v1/auth/login', { body: corpo }))
}

export function registrar(corpo: Esquemas['RegistrarRequest']) {
  return dados<Tokens>(api.POST('/api/v1/auth/registrar', { body: corpo }))
}

export function sair(refreshToken: string) {
  return semConteudo(api.POST('/api/v1/auth/logout', { body: { refreshToken } }))
}

export function pedirRedefinicaoDeSenha(corpo: Esquemas['EsqueciSenhaRequest']) {
  return semConteudo(api.POST('/api/v1/auth/esqueci-senha', { body: corpo }))
}

export function redefinirSenha(corpo: Esquemas['RedefinirSenhaRequest']) {
  return semConteudo(api.POST('/api/v1/auth/redefinir-senha', { body: corpo }))
}
