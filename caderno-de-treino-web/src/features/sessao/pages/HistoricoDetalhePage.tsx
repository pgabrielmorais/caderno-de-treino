import { ArrowLeft, Trash2 } from 'lucide-react'
import { useState, type ReactNode } from 'react'
import { Link, Navigate, useNavigate, useParams, useSearchParams } from 'react-router'
import { useUnidadePeso } from '@/features/usuario'
import { ehErroDaApi } from '@/shared/api'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { Cartao } from '@/shared/components/ui/Cartao'
import { DialogoConfirmacao } from '@/shared/components/ui/DialogoConfirmacao'
import { Carregando, ErroAoCarregar, EstadoVazio } from '@/shared/components/ui/Estados'
import { Selo } from '@/shared/components/ui/Selo'
import { formatarDataHora } from '@/shared/lib/datas'
import { ListaSeries } from '../components/ListaSeries'
import { ResumoSessao } from '../components/ResumoSessao'
import { montarExerciciosDoTreino } from '../exerciciosDoTreino'
import { useExcluirSessao, useSessao } from '../hooks'

type HistoricoDetalhePageProps = {
  /** Espaço para os recordes batidos no treino (feature estatistica, montado em app/rotas.tsx). */
  recordes?: (sessaoId: string) => ReactNode
}

/** /historico/:id — detalhe de um treino. Com ?finalizado=1 vira o "resumo" logo após finalizar. */
export function HistoricoDetalhePage({ recordes }: HistoricoDetalhePageProps) {
  const { id = '' } = useParams()
  const [parametros] = useSearchParams()
  const navegar = useNavigate()
  const unidade = useUnidadePeso()
  const consulta = useSessao(id)
  const excluir = useExcluirSessao()
  const [confirmando, setConfirmando] = useState(false)

  if (consulta.isPending) return <Carregando />
  if (ehErroDaApi(consulta.error, 404)) return <EstadoVazio titulo="Treino não encontrado." />
  if (consulta.isError) return <ErroAoCarregar erro={consulta.error} aoTentarDeNovo={() => consulta.refetch()} />
  const sessao = consulta.data
  if (sessao.emAndamento) return <Navigate to="/treino" replace />

  return (
    <Pagina
      titulo={sessao.nome ?? 'Treino'}
      descricao={
        <span className="flex flex-wrap items-center gap-2">
          <Link to="/historico" className="inline-flex items-center gap-1 text-primaria hover:underline">
            <ArrowLeft className="h-3 w-3" /> Histórico
          </Link>
          {formatarDataHora(sessao.inicio)}
          {sessao.deload && <Selo cor="alerta">Deload</Selo>}
        </span>
      }
      acoes={
        <Botao variante="secundario" onClick={() => setConfirmando(true)}>
          <Trash2 className="h-4 w-4" /> Excluir
        </Botao>
      }
    >
      {parametros.get('finalizado') && <Aviso tipo="sucesso">Treino finalizado! Bom trabalho.</Aviso>}
      <ResumoSessao sessao={sessao} unidade={unidade} />
      {recordes?.(id)}
      {sessao.observacao && <Cartao className="text-sm whitespace-pre-line">{sessao.observacao}</Cartao>}
      {montarExerciciosDoTreino(sessao.series ?? []).map((item) => (
        <Cartao key={item.chave} className="flex flex-col gap-2">
          <Link to={`/exercicios/${item.exercicioId}`} className="font-semibold hover:text-primaria hover:underline">
            {item.nome}
          </Link>
          <ListaSeries series={item.series} unidade={unidade} />
        </Cartao>
      ))}
      <DialogoConfirmacao
        aberto={confirmando}
        titulo="Excluir treino?"
        textoConfirmar="Excluir"
        perigo
        carregando={excluir.isPending}
        erro={excluir.error}
        aoFechar={() => setConfirmando(false)}
        aoConfirmar={() => excluir.mutate(id, { onSuccess: () => navegar('/historico', { replace: true }) })}
      >
        O treino será apagado do histórico e das estatísticas. Não dá para desfazer.
      </DialogoConfirmacao>
    </Pagina>
  )
}
