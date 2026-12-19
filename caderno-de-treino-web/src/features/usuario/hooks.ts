/** Hooks do perfil. O usuário logado fica no cache com a chave ['usuario']. */
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import type { UnidadePeso } from '@/shared/lib/peso'
import { alterarSenha, atualizarUsuario, buscarUsuario, excluirConta } from './api'

const CHAVE = ['usuario'] as const

export function useUsuario() {
  return useQuery({ queryKey: CHAVE, queryFn: buscarUsuario, staleTime: 5 * 60_000 })
}

/** Unidade preferida (kg ou lb) para mostrar pesos. Enquanto carrega, kg. */
export function useUnidadePeso(): UnidadePeso {
  return useUsuario().data?.unidadePeso ?? 'KG'
}

export function useAtualizarUsuario() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: atualizarUsuario,
    // A API devolve o usuário atualizado: colocamos direto no cache (sem buscar de novo).
    onSuccess: (usuario) => queryClient.setQueryData(CHAVE, usuario),
  })
}

export function useAlterarSenha() {
  return useMutation({ mutationFn: alterarSenha })
}

export function useExcluirConta() {
  return useMutation({ mutationFn: excluirConta })
}
