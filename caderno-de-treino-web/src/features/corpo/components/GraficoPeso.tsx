import { CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { CORES_GRAFICO, EIXO, ESTILO_TOOLTIP } from '@/shared/components/ui/graficos'
import { formatarDiaMes } from '@/shared/lib/datas'
import { formatarNumero } from '@/shared/lib/numeros'
import { kgParaUnidade, siglaUnidade, type UnidadePeso } from '@/shared/lib/peso'
import type { Medida } from '../api'

/** Peso ao longo do tempo (uma linha; o título do cartão diz o que é). */
export function GraficoPeso({ medidas, unidade }: { medidas: Medida[]; unidade: UnidadePeso }) {
  const dados = medidas
    .filter((m) => m.pesoKg != null && m.data)
    .map((m) => ({ data: formatarDiaMes(m.data!), peso: kgParaUnidade(m.pesoKg!, unidade) }))
  if (dados.length === 0) return <p className="text-sm text-suave">Registre seu peso para ver o gráfico.</p>
  return (
    <div className="h-56">
      <ResponsiveContainer width="100%" height="100%">
        <LineChart data={dados} margin={{ top: 8, right: 8, bottom: 0, left: 0 }}>
          <CartesianGrid vertical={false} stroke={CORES_GRAFICO.grade} />
          <XAxis dataKey="data" {...EIXO} />
          <YAxis {...EIXO} width={44} domain={['auto', 'auto']} />
          <Tooltip {...ESTILO_TOOLTIP} formatter={(v) => [`${formatarNumero(Number(v))} ${siglaUnidade(unidade)}`, 'Peso']} />
          <Line dataKey="peso" stroke={CORES_GRAFICO.serie1} strokeWidth={2} dot={{ r: 4 }} />
        </LineChart>
      </ResponsiveContainer>
    </div>
  )
}
