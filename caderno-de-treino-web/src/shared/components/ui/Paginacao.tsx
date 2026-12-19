import { Botao } from './Botao'

type PaginacaoProps = {
  /** Página atual, começando em 0 (como a API). */
  pagina: number
  totalPaginas: number
  aoMudar: (pagina: number) => void
}

export function Paginacao({ pagina, totalPaginas, aoMudar }: PaginacaoProps) {
  if (totalPaginas <= 1) return null
  return (
    <nav className="flex items-center justify-center gap-3 py-2" aria-label="Paginação">
      <Botao variante="secundario" tamanho="pequeno" disabled={pagina === 0} onClick={() => aoMudar(pagina - 1)}>
        Anterior
      </Botao>
      <span className="text-sm text-suave">
        Página {pagina + 1} de {totalPaginas}
      </span>
      <Botao
        variante="secundario"
        tamanho="pequeno"
        disabled={pagina + 1 >= totalPaginas}
        onClick={() => aoMudar(pagina + 1)}
      >
        Próxima
      </Botao>
    </nav>
  )
}
