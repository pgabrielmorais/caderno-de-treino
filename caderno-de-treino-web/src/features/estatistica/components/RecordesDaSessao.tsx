import { Trophy } from 'lucide-react'
import { useUnidadePeso } from '@/features/usuario'
import { Cartao, TituloCartao } from '@/shared/components/ui/Cartao'
import { formatarPeso } from '@/shared/lib/peso'
import { TIPOS_RECORDE } from '@/shared/lib/rotulos'
import { useRecordesDaSessao } from '../hooks'
import { ehPeso } from '../recordes'

/** Recordes batidos num treino. Não mostra nada se não houver nenhum. */
export function RecordesDaSessao({ sessaoId }: { sessaoId: string }) {
  const unidade = useUnidadePeso()
  const { data } = useRecordesDaSessao(sessaoId)
  if (!data?.length) return null
  return (
    <Cartao className="flex flex-col gap-2 border-alerta/50">
      <TituloCartao className="flex items-center gap-2">
        <Trophy className="h-5 w-5 text-alerta" aria-hidden /> Recordes batidos neste treino
      </TituloCartao>
      <ul className="text-sm">
        {data.map((r) => (
          <li key={`${r.exercicioId}-${r.tipo}`}>
            <strong>{r.exercicioNome}</strong> — {r.tipo && TIPOS_RECORDE[r.tipo]}:{' '}
            {r.tipo && ehPeso(r.tipo) ? formatarPeso(r.valor, unidade) : `${r.valor} reps`}
          </li>
        ))}
      </ul>
    </Cartao>
  )
}
