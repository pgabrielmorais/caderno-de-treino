import { useState } from 'react'
import { Carregando, ErroAoCarregar, EstadoVazio } from '@/shared/components/ui/Estados'
import { Paginacao } from '@/shared/components/ui/Paginacao'
import { useDebounce } from '@/shared/hooks/useDebounce'
import type { Exercicio, FiltrosExercicios as Filtros } from '../api'
import { useExercicios } from '../hooks'
import { FiltrosExercicios } from './FiltrosExercicios'
import { ListaExercicios } from './ListaExercicios'

type BuscaDeExerciciosProps = {
  aoEscolher?: (exercicio: Exercicio) => void
  prefixo?: string
}

/** Filtros + lista paginada. Usado na página do catálogo e dentro do seletor. */
export function BuscaDeExercicios({ aoEscolher, prefixo }: BuscaDeExerciciosProps) {
  const [filtros, setFiltros] = useState<Filtros>({ pagina: 0 })
  // Espera a pessoa parar de digitar antes de buscar.
  const q = useDebounce(filtros.q, 300)
  const consulta = useExercicios({ ...filtros, q })

  return (
    <div className="flex flex-col gap-4">
      <FiltrosExercicios filtros={filtros} aoMudar={setFiltros} prefixo={prefixo} />
      {consulta.isPending ? (
        <Carregando />
      ) : consulta.isError ? (
        <ErroAoCarregar erro={consulta.error} aoTentarDeNovo={() => consulta.refetch()} />
      ) : consulta.data.conteudo?.length ? (
        <>
          <ListaExercicios exercicios={consulta.data.conteudo} aoEscolher={aoEscolher} />
          <Paginacao
            pagina={consulta.data.pagina ?? 0}
            totalPaginas={consulta.data.totalPaginas ?? 0}
            aoMudar={(pagina) => setFiltros({ ...filtros, pagina })}
          />
        </>
      ) : (
        <EstadoVazio titulo="Nenhum exercício encontrado com esses filtros." />
      )}
    </div>
  )
}
