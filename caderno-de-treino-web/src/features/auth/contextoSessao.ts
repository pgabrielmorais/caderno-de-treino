import { createContext, useContext } from 'react'
import type { Tokens } from './api'

/**
 * Estado da sessão do usuário:
 *  - verificando: o site acabou de abrir e está renovando o token salvo (ainda não sabe se está logado);
 *  - logado / deslogado.
 */
export type EstadoSessao = 'verificando' | 'logado' | 'deslogado'

export type Sessao = {
  estado: EstadoSessao
  /** Guarda os tokens recebidos no login/cadastro e marca como logado. */
  iniciarSessao: (tokens: Tokens) => void
  /** Sair: avisa a API, apaga os tokens e limpa o cache de dados. */
  encerrarSessao: () => Promise<void>
}

export const ContextoSessao = createContext<Sessao | null>(null)

export function useSessao() {
  const sessao = useContext(ContextoSessao)
  if (!sessao) throw new Error('useSessao precisa estar dentro de <ProvedorDeSessao>')
  return sessao
}
