import { useQueryClient } from '@tanstack/react-query'
import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { aoPerderSessao, limparTokens, obterRefreshToken, renovarSessao, salvarTokens } from '@/shared/api'
import { sair, type Tokens } from '../api'
import { ContextoSessao, type EstadoSessao } from '../contextoSessao'

/**
 * Guarda se o usuário está logado e disponibiliza isso para o site inteiro (useSessao()).
 * Fica em volta de tudo, no App.tsx.
 */
export function ProvedorDeSessao({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient()
  // Ao abrir o site: se há refresh token salvo, ainda precisamos renová-lo para saber se vale.
  const [estado, setEstado] = useState<EstadoSessao>(() => (obterRefreshToken() ? 'verificando' : 'deslogado'))

  useEffect(() => {
    if (estado !== 'verificando') return
    // renovarSessao() reaproveita a mesma chamada se for chamado duas vezes (StrictMode).
    renovarSessao().then((renovou) => setEstado(renovou ? 'logado' : 'deslogado'))
  }, [estado])

  // Se o cliente HTTP não conseguir renovar o token no meio do uso, a sessão acabou.
  useEffect(
    () =>
      aoPerderSessao(() => {
        setEstado('deslogado')
        queryClient.clear()
      }),
    [queryClient],
  )

  const iniciarSessao = useCallback(
    (tokens: Tokens) => {
      queryClient.clear() // nada de dados de um usuário anterior no cache
      salvarTokens(tokens)
      setEstado('logado')
    },
    [queryClient],
  )

  const encerrarSessao = useCallback(async () => {
    const refreshToken = obterRefreshToken()
    try {
      if (refreshToken) await sair(refreshToken)
    } catch {
      // Mesmo se a API falhar, saímos localmente.
    }
    limparTokens()
    queryClient.clear()
    setEstado('deslogado')
  }, [queryClient])

  const valor = useMemo(() => ({ estado, iniciarSessao, encerrarSessao }), [estado, iniciarSessao, encerrarSessao])
  return <ContextoSessao value={valor}>{children}</ContextoSessao>
}
