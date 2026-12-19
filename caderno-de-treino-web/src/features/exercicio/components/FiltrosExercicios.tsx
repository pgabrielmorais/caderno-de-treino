import { Search } from 'lucide-react'
import { CaixaDeMarcar, Entrada, Rotulo, Selecao } from '@/shared/components/ui/Campos'
import { EQUIPAMENTOS, GRUPOS_MUSCULARES, opcoes, type Equipamento, type GrupoMuscular } from '@/shared/lib/rotulos'
import type { FiltrosExercicios as Filtros } from '../api'

type FiltrosExerciciosProps = {
  filtros: Filtros
  aoMudar: (filtros: Filtros) => void
  /** Prefixo dos ids dos campos (a mesma tela pode ter dois filtros: página e seletor). */
  prefixo?: string
}

/** Busca por texto + grupo muscular + equipamento. Só desenha; quem guarda os filtros é a página. */
export function FiltrosExercicios({ filtros, aoMudar, prefixo = 'filtro' }: FiltrosExerciciosProps) {
  const mudar = (parcial: Partial<Filtros>) => aoMudar({ ...filtros, ...parcial, pagina: 0 })

  return (
    <div className="grid gap-3 sm:grid-cols-[2fr_1fr_1fr]">
      <div className="relative">
        <Rotulo htmlFor={`${prefixo}-q`} className="sr-only">
          Buscar exercício
        </Rotulo>
        <Search className="pointer-events-none absolute top-3 left-3 h-4 w-4 text-suave" aria-hidden />
        <Entrada
          id={`${prefixo}-q`}
          type="search"
          placeholder="Buscar exercício..."
          className="pl-9"
          value={filtros.q ?? ''}
          onChange={(e) => mudar({ q: e.target.value })}
        />
      </div>
      <div>
        <Rotulo htmlFor={`${prefixo}-grupo`} className="sr-only">
          Grupo muscular
        </Rotulo>
        <Selecao
          id={`${prefixo}-grupo`}
          value={filtros.grupo ?? ''}
          onChange={(e) => mudar({ grupo: (e.target.value || undefined) as GrupoMuscular | undefined })}
        >
          <option value="">Todos os grupos</option>
          {opcoes(GRUPOS_MUSCULARES).map((o) => (
            <option key={o.valor} value={o.valor}>
              {o.rotulo}
            </option>
          ))}
        </Selecao>
      </div>
      <div>
        <Rotulo htmlFor={`${prefixo}-equipamento`} className="sr-only">
          Equipamento
        </Rotulo>
        <Selecao
          id={`${prefixo}-equipamento`}
          value={filtros.equipamento ?? ''}
          onChange={(e) => mudar({ equipamento: (e.target.value || undefined) as Equipamento | undefined })}
        >
          <option value="">Todos os equipamentos</option>
          {opcoes(EQUIPAMENTOS).map((o) => (
            <option key={o.valor} value={o.valor}>
              {o.rotulo}
            </option>
          ))}
        </Selecao>
      </div>
      <CaixaDeMarcar
        id={`${prefixo}-personalizados`}
        rotulo="Só os meus exercícios"
        checked={!!filtros.somentePersonalizados}
        onChange={(e) => mudar({ somentePersonalizados: e.target.checked })}
      />
    </div>
  )
}
