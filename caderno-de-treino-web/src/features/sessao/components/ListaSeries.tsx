import { Pencil, Trash2 } from 'lucide-react'
import { Botao } from '@/shared/components/ui/Botao'
import { Selo } from '@/shared/components/ui/Selo'
import { formatarPeso, type UnidadePeso } from '@/shared/lib/peso'
import { TIPOS_SERIE } from '@/shared/lib/rotulos'
import type { Serie } from '../api'

type ListaSeriesProps = {
  series: Serie[]
  unidade: UnidadePeso
  aoEditar?: (serie: Serie) => void
  aoRemover?: (serie: Serie) => void
}

/** Séries feitas de um exercício: "1. 10 × 60 kg · RIR 2". */
export function ListaSeries({ series, unidade, aoEditar, aoRemover }: ListaSeriesProps) {
  if (series.length === 0) return null
  return (
    <ol className="flex flex-col divide-y divide-borda rounded-lg border border-borda text-sm">
      {series.map((serie, i) => (
        <li key={serie.id} className="flex items-center gap-2 px-3 py-1.5">
          <span className="w-5 text-suave">{i + 1}.</span>
          <span className="flex-1">
            <strong>{serie.reps}</strong> × {formatarPeso(serie.cargaKg, unidade)}
            {serie.rir !== undefined && serie.rir !== null && <span className="text-suave"> · RIR {serie.rir}</span>}
          </span>
          {serie.tipo && serie.tipo !== 'TRABALHO' && <Selo cor="alerta">{TIPOS_SERIE[serie.tipo]}</Selo>}
          {aoEditar && (
            <Botao variante="fantasma" tamanho="icone" aria-label={`Corrigir série ${i + 1}`} onClick={() => aoEditar(serie)}>
              <Pencil className="h-4 w-4" />
            </Botao>
          )}
          {aoRemover && (
            <Botao variante="fantasma" tamanho="icone" aria-label={`Remover série ${i + 1}`} onClick={() => aoRemover(serie)}>
              <Trash2 className="h-4 w-4 text-perigo" />
            </Botao>
          )}
        </li>
      ))}
    </ol>
  )
}
