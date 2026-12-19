import { formatarNumero } from '@/shared/lib/numeros'
import { GRUPOS_MUSCULARES, type GrupoMuscular } from '@/shared/lib/rotulos'
import type { SemanaVolume } from '../api'

/**
 * Séries por grupo muscular no período, como barras horizontais simples (maior primeiro).
 * Uma cor só: a identidade vem do nome escrito ao lado, não da cor.
 * Grupos secundários contam meia série na API, por isso pode aparecer "1,5".
 */
export function SeriesPorGrupo({ semanas }: { semanas: SemanaVolume[] }) {
  const totais = new Map<string, number>()
  for (const s of semanas) {
    for (const [grupo, series] of Object.entries(s.seriesPorGrupo ?? {})) totais.set(grupo, (totais.get(grupo) ?? 0) + series)
  }
  const linhas = [...totais.entries()].sort((a, b) => b[1] - a[1])
  const maximo = Math.max(1, ...linhas.map(([, n]) => n))
  if (linhas.length === 0) return <p className="text-sm text-suave">Sem séries registradas no período.</p>

  return (
    <ul className="flex flex-col gap-1.5 text-sm">
      {linhas.map(([grupo, series]) => (
        <li key={grupo} className="grid grid-cols-[8rem_1fr_2.5rem] items-center gap-2">
          <span className="truncate">{GRUPOS_MUSCULARES[grupo as GrupoMuscular] ?? grupo}</span>
          <span className="h-3 rounded-r bg-serie-1" style={{ width: `${(series / maximo) * 100}%` }} title={`${formatarNumero(series)} séries`} />
          <span className="text-right tabular-nums">{formatarNumero(series)}</span>
        </li>
      ))}
    </ul>
  )
}
