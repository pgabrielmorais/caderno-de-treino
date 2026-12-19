import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { CORES_GRAFICO, EIXO, ESTILO_TOOLTIP } from '@/shared/components/ui/graficos'
import { TabelaDoGrafico } from '@/shared/components/ui/TabelaDoGrafico'
import { formatarDiaMes } from '@/shared/lib/datas'
import { formatarNumero } from '@/shared/lib/numeros'
import { formatarPeso, kgParaUnidade, siglaUnidade, type UnidadePeso } from '@/shared/lib/peso'
import type { SemanaVolume } from '../api'

/** Volume total (reps × carga) por semana. Uma série só: o título já diz o que é, sem legenda. */
export function GraficoVolume({ semanas, unidade }: { semanas: SemanaVolume[]; unidade: UnidadePeso }) {
  const dados = semanas.map((s) => ({
    semana: s.inicioSemana ? formatarDiaMes(s.inicioSemana) : '',
    volume: kgParaUnidade(s.volumeKg ?? 0, unidade),
    treinos: s.treinos ?? 0,
  }))
  return (
    <div className="flex flex-col gap-2">
      <div className="h-56">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={dados} margin={{ top: 8, right: 8, bottom: 0, left: 0 }}>
            <CartesianGrid vertical={false} stroke={CORES_GRAFICO.grade} />
            <XAxis dataKey="semana" {...EIXO} />
            <YAxis {...EIXO} width={56} tickFormatter={(v: number) => formatarNumero(v, 0)} />
            <Tooltip
              {...ESTILO_TOOLTIP}
              cursor={{ fill: 'var(--color-destaque)' }}
              labelFormatter={(rotulo) => `Semana de ${rotulo}`}
              formatter={(valor) => [`${formatarNumero(Number(valor), 0)} ${siglaUnidade(unidade)}`, 'Volume']}
            />
            <Bar dataKey="volume" fill={CORES_GRAFICO.serie1} radius={[4, 4, 0, 0]} maxBarSize={36} />
          </BarChart>
        </ResponsiveContainer>
      </div>
      <TabelaDoGrafico
        colunas={['Semana de', 'Treinos', 'Volume']}
        linhas={semanas.map((s) => [s.inicioSemana ? formatarDiaMes(s.inicioSemana) : '', s.treinos ?? 0, formatarPeso(s.volumeKg ?? 0, unidade)])}
      />
    </div>
  )
}
