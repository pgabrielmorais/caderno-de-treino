import { ChevronRight } from 'lucide-react'
import { Link } from 'react-router'
import { Selo } from '@/shared/components/ui/Selo'
import { EQUIPAMENTOS, GRUPOS_MUSCULARES } from '@/shared/lib/rotulos'
import type { Exercicio } from '../api'

type ListaExerciciosProps = {
  exercicios: Exercicio[]
  /** Se informado, cada item vira um botão "escolher" (modo seletor); senão, um link para o detalhe. */
  aoEscolher?: (exercicio: Exercicio) => void
}

export function ListaExercicios({ exercicios, aoEscolher }: ListaExerciciosProps) {
  return (
    <ul className="divide-y divide-borda overflow-hidden rounded-xl border border-borda bg-superficie">
      {exercicios.map((exercicio) => {
        const conteudo = (
          <>
            <div className="min-w-0 flex-1">
              <p className="flex flex-wrap items-center gap-2 font-medium">
                {exercicio.nome}
                {exercicio.personalizado && <Selo cor="primaria">Meu</Selo>}
                {exercicio.ativo === false && <Selo cor="alerta">Inativo</Selo>}
              </p>
              <p className="text-xs text-suave">
                {(exercicio.gruposPrincipais ?? []).map((g) => GRUPOS_MUSCULARES[g]).join(', ')}
                {exercicio.equipamento && ` · ${EQUIPAMENTOS[exercicio.equipamento]}`}
              </p>
            </div>
            <ChevronRight className="h-4 w-4 shrink-0 text-suave" aria-hidden />
          </>
        )
        const classes = 'flex w-full cursor-pointer items-center gap-3 px-4 py-3 text-left hover:bg-destaque'
        return (
          <li key={exercicio.id}>
            {aoEscolher ? (
              <button type="button" className={classes} onClick={() => aoEscolher(exercicio)}>
                {conteudo}
              </button>
            ) : (
              <Link to={`/exercicios/${exercicio.id}`} className={classes}>
                {conteudo}
              </Link>
            )}
          </li>
        )
      })}
    </ul>
  )
}
