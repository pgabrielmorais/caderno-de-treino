import { CartesianGrid, Legend, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { useUnidadePeso } from '@/features/usuario'
import { Cartao, TituloCartao } from '@/shared/components/ui/Cartao'
import { Carregando, ErroAoCarregar } from '@/shared/components/ui/Estados'
import { CORES_GRAFICO, EIXO, ESTILO_TOOLTIP } from '@/shared/components/ui/graficos'
import { TabelaDoGrafico } from '@/shared/components/ui/TabelaDoGrafico'
import { formatarData, formatarDiaMes } from '@/shared/lib/datas'
import { formatarNumero } from '@/shared/lib/numeros'
import { formatarPeso, kgParaUnidade, siglaUnidade } from '@/shared/lib/peso'
import { useEvolucao } from '../hooks'

/**
 * Evolução de um exercício: melhor carga e 1RM estimado de cada treino.
 * As duas linhas estão na mesma unidade (peso), então dividem o mesmo eixo; a legenda diz qual é qual.
 */
export function GraficoEvolucao({ exercicioId }: { exercicioId: string }) {
  const unidade = useUnidadePeso()
  const consulta = useEvolucao(exercicioId)

  let conteudo
  if (consulta.isPending) conteudo = <Carregando />
  else if (consulta.isError) conteudo = <ErroAoCarregar erro={consulta.error} aoTentarDeNovo={() => consulta.refetch()} />
  else if (consulta.data.length === 0) conteudo = <p className="text-sm text-suave">Registre treinos com este exercício para ver a evolução.</p>
  else {
    const dados = consulta.data.map((p) => ({
      data: p.data ? formatarDiaMes(p.data) : '',
      carga: p.cargaMaximaKg == null ? null : kgParaUnidade(p.cargaMaximaKg, unidade),
      umRm: p.umRmEstimado == null ? null : kgParaUnidade(p.umRmEstimado, unidade),
    }))
    const sigla = siglaUnidade(unidade)
    conteudo = (
      <>
        <div className="h-64">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={dados} margin={{ top: 8, right: 8, bottom: 0, left: 0 }}>
              <CartesianGrid vertical={false} stroke={CORES_GRAFICO.grade} />
              <XAxis dataKey="data" {...EIXO} />
              <YAxis {...EIXO} width={48} domain={['auto', 'auto']} />
              <Tooltip {...ESTILO_TOOLTIP} formatter={(v, nome) => [`${formatarNumero(Number(v))} ${sigla}`, nome]} />
              <Legend
                wrapperStyle={{ fontSize: 12 }}
                // O texto da legenda fica na cor de texto; a cor da série aparece só no marcador.
                formatter={(nome) => <span style={{ color: 'var(--color-texto)' }}>{nome}</span>}
              />
              <Line name="Melhor carga" dataKey="carga" stroke={CORES_GRAFICO.serie1} strokeWidth={2} dot={{ r: 4 }} connectNulls />
              <Line name="1RM estimado" dataKey="umRm" stroke={CORES_GRAFICO.serie2} strokeWidth={2} dot={{ r: 4 }} connectNulls />
            </LineChart>
          </ResponsiveContainer>
        </div>
        <TabelaDoGrafico
          colunas={['Data', 'Melhor carga', '1RM estimado', 'Melhor série']}
          linhas={consulta.data.map((p) => [formatarData(p.data), formatarPeso(p.cargaMaximaKg, unidade), formatarPeso(p.umRmEstimado, unidade), p.melhorSerie ?? '—'])}
        />
      </>
    )
  }

  return (
    <Cartao className="flex flex-col gap-3">
      <TituloCartao>Evolução</TituloCartao>
      {conteudo}
    </Cartao>
  )
}
