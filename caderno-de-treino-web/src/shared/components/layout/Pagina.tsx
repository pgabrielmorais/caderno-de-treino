import type { ReactNode } from 'react'

type PaginaProps = {
  titulo: string
  descricao?: ReactNode
  /** Botões do canto direito do título (ex.: "Novo plano"). */
  acoes?: ReactNode
  children: ReactNode
}

/** Estrutura padrão de toda página: título, descrição, ações e conteúdo. */
export function Pagina({ titulo, descricao, acoes, children }: PaginaProps) {
  return (
    <section className="flex flex-col gap-4">
      <header className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold">{titulo}</h1>
          {descricao && <p className="mt-1 text-sm text-suave">{descricao}</p>}
        </div>
        {acoes && <div className="flex flex-wrap gap-2">{acoes}</div>}
      </header>
      {children}
    </section>
  )
}
