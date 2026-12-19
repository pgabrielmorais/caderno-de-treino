/** Hooks de medidas e fotos. Chaves sob ['corpo']. */
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  atualizarMedida,
  enviarFoto,
  excluirFoto,
  excluirMedida,
  listarFotos,
  listarMedidas,
  registrarMedida,
  type FotoUploadRequest,
  type MedidaRequest,
} from './api'

const CHAVE_MEDIDAS = ['corpo', 'medidas'] as const
const CHAVE_FOTOS = ['corpo', 'fotos'] as const

export function useMedidas() {
  return useQuery({ queryKey: CHAVE_MEDIDAS, queryFn: () => listarMedidas() })
}

export function useSalvarMedida() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ corpo, nova }: { corpo: MedidaRequest; nova: boolean }) => (nova ? registrarMedida(corpo) : atualizarMedida(corpo.id!, corpo)),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: CHAVE_MEDIDAS }),
  })
}

export function useExcluirMedida() {
  const queryClient = useQueryClient()
  return useMutation({ mutationFn: excluirMedida, onSuccess: () => queryClient.invalidateQueries({ queryKey: CHAVE_MEDIDAS }) })
}

export function useFotos() {
  return useQuery({ queryKey: CHAVE_FOTOS, queryFn: () => listarFotos() })
}

export function useEnviarFoto() {
  const queryClient = useQueryClient()
  return useMutation({
    mutationFn: ({ arquivo, data, angulo }: { arquivo: File; data: string; angulo: FotoUploadRequest['angulo'] }) =>
      enviarFoto(arquivo, data, angulo),
    onSettled: () => queryClient.invalidateQueries({ queryKey: CHAVE_FOTOS }),
  })
}

export function useExcluirFoto() {
  const queryClient = useQueryClient()
  return useMutation({ mutationFn: excluirFoto, onSuccess: () => queryClient.invalidateQueries({ queryKey: CHAVE_FOTOS }) })
}
