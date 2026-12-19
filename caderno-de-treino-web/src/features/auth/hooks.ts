/** Hooks do TanStack Query da feature auth: cada ação vira uma "mutation" (envio que altera algo). */
import { useMutation } from '@tanstack/react-query'
import { entrar, pedirRedefinicaoDeSenha, redefinirSenha, registrar } from './api'
import { useSessao } from './contextoSessao'

export function useEntrar() {
  const { iniciarSessao } = useSessao()
  return useMutation({ mutationFn: entrar, onSuccess: iniciarSessao })
}

export function useRegistrar() {
  const { iniciarSessao } = useSessao()
  return useMutation({ mutationFn: registrar, onSuccess: iniciarSessao })
}

export function usePedirRedefinicaoDeSenha() {
  return useMutation({ mutationFn: pedirRedefinicaoDeSenha })
}

export function useRedefinirSenha() {
  return useMutation({ mutationFn: redefinirSenha })
}
