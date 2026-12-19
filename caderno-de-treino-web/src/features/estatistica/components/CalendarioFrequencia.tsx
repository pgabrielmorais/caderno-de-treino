import { addDays, format, parseISO, startOfWeek } from 'date-fns'
import { ptBR } from 'date-fns/locale'
import { cn } from '@/shared/lib/utils'
import type { Frequencia } from '../api'

/**
 * Dias treinados no estilo "calendário": uma coluna por semana, uma linha por dia (dom→sáb).
 * Dia treinado = quadrado preenchido. Passe o mouse para ver a data.
 */
export function CalendarioFrequencia({ frequencia }: { frequencia: Frequencia }) {
  if (!frequencia.de || !frequencia.ate) return null
  const treinados = new Set(frequencia.diasTreinados ?? [])
  const fim = parseISO(frequencia.ate)
  const semanas: Date[][] = []
  for (let dia = startOfWeek(parseISO(frequencia.de)); dia <= fim; dia = addDays(dia, 7)) {
    semanas.push(Array.from({ length: 7 }, (_, i) => addDays(dia, i)))
  }

  return (
    <div className="overflow-x-auto">
      <div className="flex gap-1" role="img" aria-label={`${treinados.size} dias treinados no período`}>
        {semanas.map((semana) => (
          <div key={semana[0].toISOString()} className="flex flex-col gap-1">
            {semana.map((dia) => {
              const iso = format(dia, 'yyyy-MM-dd')
              const foraDoPeriodo = iso < frequencia.de! || dia > fim
              const treinou = treinados.has(iso)
              return (
                <span
                  key={iso}
                  title={`${format(dia, "EEE, dd 'de' MMM", { locale: ptBR })}${treinou ? ' — treinou' : ''}`}
                  className={cn(
                    'h-3.5 w-3.5 rounded-sm',
                    foraDoPeriodo ? 'bg-transparent' : treinou ? 'bg-serie-1' : 'bg-borda',
                  )}
                />
              )
            })}
          </div>
        ))}
      </div>
    </div>
  )
}
