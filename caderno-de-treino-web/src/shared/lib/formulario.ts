/**
 * Mostra no formulário os erros por campo que vieram da API (ErroDaApi.erros).
 *
 * A API usa colchetes para listas ("divisoes[0].exercicios[1].repsMax"); o React Hook Form usa
 * pontos ("divisoes.0.exercicios.1.repsMax"). Esta função converte e chama setError em cada campo.
 */
import type { FieldValues, Path, UseFormSetError } from 'react-hook-form'
import { ErroDaApi } from '@/shared/api'

export function caminhoDaApiParaFormulario(caminho: string) {
  return caminho.replace(/\[(\d+)\]/g, '.$1')
}

/** Devolve true se algum erro foi colocado em um campo (senão a tela mostra um aviso geral). */
export function aplicarErrosDaApi<T extends FieldValues>(erro: unknown, setError: UseFormSetError<T>): boolean {
  if (!(erro instanceof ErroDaApi)) return false
  const entradas = Object.entries(erro.erros)
  for (const [campo, mensagem] of entradas) {
    setError(caminhoDaApiParaFormulario(campo) as Path<T>, { type: 'api', message: mensagem })
  }
  return entradas.length > 0
}
