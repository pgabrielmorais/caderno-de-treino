/** Hooks das estatísticas. Tudo sob a chave ['estatisticas'] (finalizar um treino invalida). */
import { useQuery } from '@tanstack/react-query'
import { buscarEvolucao, buscarFrequencia, buscarVolumeSemanal, listarRecordes, listarRecordesDaSessao } from './api'

export function useRecordes() {
  return useQuery({ queryKey: ['estatisticas', 'recordes'], queryFn: listarRecordes })
}

export function useRecordesDaSessao(sessaoId: string) {
  return useQuery({ queryKey: ['estatisticas', 'recordes', 'sessao', sessaoId], queryFn: () => listarRecordesDaSessao(sessaoId) })
}

export function useVolumeSemanal(semanas: number) {
  return useQuery({ queryKey: ['estatisticas', 'volume', semanas], queryFn: () => buscarVolumeSemanal(semanas) })
}

export function useFrequencia(dias: number) {
  return useQuery({ queryKey: ['estatisticas', 'frequencia', dias], queryFn: () => buscarFrequencia(dias) })
}

export function useEvolucao(exercicioId: string) {
  return useQuery({ queryKey: ['estatisticas', 'evolucao', exercicioId], queryFn: () => buscarEvolucao(exercicioId) })
}
