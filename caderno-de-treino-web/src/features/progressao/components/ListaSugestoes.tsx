import { Minus, TrendingDown, TrendingUp } from 'lucide-react'
import { Link } from 'react-router'
import { Selo } from '@/shared/components/ui/Selo'
import { formatarSegundos } from '@/shared/lib/datas'
import { formatarPeso, type UnidadePeso } from '@/shared/lib/peso'
import { ACOES_SUGESTAO } from '@/shared/lib/rotulos'
import type { TreinoDoDia } from '../api'

const ACAO = {
  AUMENTAR: { icone: TrendingUp, cor: 'sucesso' },
  MANTER: { icone: Minus, cor: 'neutro' },
  REDUZIR: { icone: TrendingDown, cor: 'alerta' },
} as const

/** Exercícios da divisão de hoje com a carga e as reps sugeridas (progressão dupla) e o porquê. */
export function ListaSugestoes({ treino, unidade }: { treino: TreinoDoDia; unidade: UnidadePeso }) {
  const prescricoes = treino.divisao?.exercicios ?? []
  return (
    <ol className="divide-y divide-borda overflow-hidden rounded-xl border border-borda bg-superficie">
      {prescricoes.map((p, i) => {
        const s = treino.sugestoes?.find((x) => x.exercicioPrescritoId === p.id)
        const acao = s?.acao ? ACAO[s.acao] : null
        return (
          <li key={p.id} className="flex flex-col gap-1 px-4 py-3 sm:flex-row sm:items-center sm:gap-4">
            <div className="min-w-0 flex-1">
              <Link to={`/exercicios/${p.exercicioId}`} className="font-medium hover:text-primaria hover:underline">
                {i + 1}. {p.exercicioNome}
              </Link>
              <p className="text-xs text-suave">
                {p.series} × {p.repsMin}–{p.repsMax} · descanso {formatarSegundos(p.descansoSeg)}
              </p>
              {s?.motivo && <p className="text-xs text-suave">{s.motivo}</p>}
            </div>
            <div className="flex items-center gap-2">
              {s?.cargaKg != null ? (
                <span className="text-lg font-semibold">
                  {formatarPeso(s.cargaKg, unidade)} <span className="text-sm font-normal text-suave">× {s.repsAlvo}</span>
                </span>
              ) : (
                <span className="text-sm text-suave">Escolha a carga</span>
              )}
              {acao && s?.acao && (
                <Selo cor={acao.cor}>
                  <acao.icone className="mr-1 h-3 w-3" aria-hidden />
                  {ACOES_SUGESTAO[s.acao]}
                </Selo>
              )}
            </div>
          </li>
        )
      })}
    </ol>
  )
}
