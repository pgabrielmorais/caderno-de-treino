import { Cartao } from '@/shared/components/ui/Cartao'
import { formatarDuracao } from '@/shared/lib/datas'
import { formatarPeso, type UnidadePeso } from '@/shared/lib/peso'
import type { Sessao } from '../api'

/** Números do treino: duração, séries, volume (soma de reps × carga) e esforço. */
export function ResumoSessao({ sessao, unidade }: { sessao: Sessao; unidade: UnidadePeso }) {
  const itens = [
    ['Duração', formatarDuracao(sessao.duracaoMin)],
    ['Séries', String(sessao.totalSeries ?? 0)],
    ['Volume', formatarPeso(sessao.volumeTotalKg ?? 0, unidade)],
    ['Esforço', sessao.rpeSessao ? `${sessao.rpeSessao}/10` : '—'],
  ]
  return (
    <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
      {itens.map(([rotulo, valor]) => (
        <Cartao key={rotulo} className="p-3">
          <p className="text-xs text-suave">{rotulo}</p>
          <p className="text-lg font-semibold">{valor}</p>
        </Cartao>
      ))}
    </div>
  )
}
