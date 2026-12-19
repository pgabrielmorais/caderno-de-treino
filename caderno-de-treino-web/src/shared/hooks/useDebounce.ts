import { useEffect, useState } from 'react'

/**
 * Devolve o valor só depois que ele parar de mudar por `atrasoMs`.
 * Uso: buscar exercícios enquanto a pessoa digita, sem uma chamada à API por tecla.
 */
export function useDebounce<T>(valor: T, atrasoMs = 300): T {
  const [atrasado, setAtrasado] = useState(valor)
  useEffect(() => {
    const id = setTimeout(() => setAtrasado(valor), atrasoMs)
    return () => clearTimeout(id)
  }, [valor, atrasoMs])
  return atrasado
}
