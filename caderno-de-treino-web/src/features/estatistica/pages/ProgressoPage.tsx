import { useState } from 'react'
import { useUnidadePeso } from '@/features/usuario'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Cartao, TituloCartao } from '@/shared/components/ui/Cartao'
import { Rotulo, Selecao } from '@/shared/components/ui/Campos'
import { Carregando, ErroAoCarregar, EstadoVazio } from '@/shared/components/ui/Estados'
import { formatarNumero } from '@/shared/lib/numeros'
import { CalendarioFrequencia } from '../components/CalendarioFrequencia'
import { GraficoVolume } from '../components/GraficoVolume'
import { SeriesPorGrupo } from '../components/SeriesPorGrupo'
import { TabelaRecordes } from '../components/TabelaRecordes'
import { useFrequencia, useRecordes, useVolumeSemanal } from '../hooks'

/** /progresso — frequência, volume semanal, séries por grupo e recordes pessoais. */
export function ProgressoPage() {
  const unidade = useUnidadePeso()
  const [semanas, setSemanas] = useState(8)
  const volume = useVolumeSemanal(semanas)
  const frequencia = useFrequencia(semanas * 7)
  const recordes = useRecordes()

  return (
    <Pagina
      titulo="Progresso"
      acoes={
        <div className="flex items-center gap-2">
          <Rotulo htmlFor="periodo">Período</Rotulo>
          <Selecao id="periodo" value={semanas} onChange={(e) => setSemanas(Number(e.target.value))} className="w-auto">
            <option value={4}>4 semanas</option>
            <option value={8}>8 semanas</option>
            <option value={12}>12 semanas</option>
            <option value={26}>6 meses</option>
          </Selecao>
        </div>
      }
    >
      <Cartao className="flex flex-col gap-3">
        <TituloCartao>Frequência</TituloCartao>
        {frequencia.isPending ? (
          <Carregando />
        ) : frequencia.isError ? (
          <ErroAoCarregar erro={frequencia.error} aoTentarDeNovo={() => frequencia.refetch()} />
        ) : (
          <>
            <div className="grid grid-cols-3 gap-3 text-sm">
              <p>
                <span className="block text-2xl font-bold">{frequencia.data.totalTreinos ?? 0}</span>treinos
              </p>
              <p>
                <span className="block text-2xl font-bold">{formatarNumero(frequencia.data.mediaTreinosPorSemana)}</span>
                por semana
              </p>
              <p>
                <span className="block text-2xl font-bold">{frequencia.data.sequenciaSemanas ?? 0}</span>
                semanas seguidas
              </p>
            </div>
            <CalendarioFrequencia frequencia={frequencia.data} />
          </>
        )}
      </Cartao>

      <div className="grid gap-4 lg:grid-cols-[2fr_1fr]">
        <Cartao className="flex flex-col gap-3">
          <TituloCartao>Volume semanal</TituloCartao>
          {volume.isPending ? <Carregando /> : volume.isError ? <ErroAoCarregar erro={volume.error} /> : <GraficoVolume semanas={volume.data} unidade={unidade} />}
        </Cartao>
        <Cartao className="flex flex-col gap-3">
          <TituloCartao>Séries por grupo muscular</TituloCartao>
          {volume.data && <SeriesPorGrupo semanas={volume.data} />}
        </Cartao>
      </div>

      <section className="flex flex-col gap-2">
        <h2 className="text-lg font-semibold">Recordes pessoais</h2>
        {recordes.isPending ? (
          <Carregando />
        ) : recordes.isError ? (
          <ErroAoCarregar erro={recordes.error} aoTentarDeNovo={() => recordes.refetch()} />
        ) : recordes.data.length === 0 ? (
          <EstadoVazio titulo="Seus recordes aparecem aqui depois do primeiro treino." />
        ) : (
          <TabelaRecordes recordes={recordes.data} unidade={unidade} />
        )}
      </section>
    </Pagina>
  )
}
