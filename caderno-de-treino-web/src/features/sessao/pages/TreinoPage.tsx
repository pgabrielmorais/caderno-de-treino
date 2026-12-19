import { CheckCircle2, Plus, Trash2 } from 'lucide-react'
import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { SeletorExercicio } from '@/features/exercicio'
import { useUnidadePeso } from '@/features/usuario'
import type { Esquemas } from '@/shared/api'
import { mensagemDeErro } from '@/shared/api'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { DialogoConfirmacao } from '@/shared/components/ui/DialogoConfirmacao'
import { Carregando, ErroAoCarregar, EstadoVazio } from '@/shared/components/ui/Estados'
import { classesDeBotao } from '@/shared/components/ui/estilosBotao'
import { Selo } from '@/shared/components/ui/Selo'
import { formatarHaQuantoTempo } from '@/shared/lib/datas'
import { CartaoExercicioDoTreino } from '../components/CartaoExercicioDoTreino'
import { DialogoFinalizar } from '../components/DialogoFinalizar'
import { montarExerciciosDoTreino } from '../exerciciosDoTreino'
import { useExcluirSessao, useFinalizarSessao, useIniciarSessao, useSessaoEmAndamento } from '../hooks'

type TreinoPageProps = {
  /** Divisão do plano deste treino (exercícios prescritos). Vem da feature progressao, via app/. */
  divisao?: Esquemas['DivisaoResponse']
  /** Cargas sugeridas pela progressão dupla. */
  sugestoes?: Esquemas['SugestaoCargaResponse'][]
}

/** /treino — o treino em andamento: registrar séries, finalizar ou descartar. */
export function TreinoPage({ divisao, sugestoes }: TreinoPageProps) {
  const navegar = useNavigate()
  const unidade = useUnidadePeso()
  const consulta = useSessaoEmAndamento()
  const iniciar = useIniciarSessao()
  const finalizar = useFinalizarSessao()
  const descartar = useExcluirSessao()
  const [extras, setExtras] = useState<{ id: string; nome: string }[]>([])
  const [escolhendo, setEscolhendo] = useState(false)
  const [finalizando, setFinalizando] = useState(false)
  const [descartando, setDescartando] = useState(false)

  if (consulta.isPending) return <Carregando />
  if (consulta.isError) return <ErroAoCarregar erro={consulta.error} aoTentarDeNovo={() => consulta.refetch()} />

  const sessao = consulta.data
  if (!sessao) {
    return (
      <Pagina titulo="Treino">
        <EstadoVazio titulo="Nenhum treino em andamento.">
          <div className="flex flex-wrap justify-center gap-2">
            <Link to="/" className={classesDeBotao()}>
              Ver o treino de hoje
            </Link>
            <Botao variante="secundario" carregando={iniciar.isPending} onClick={() => iniciar.mutate({ id: crypto.randomUUID(), deload: false })}>
              Começar treino livre
            </Botao>
          </div>
          {iniciar.isError && <Aviso tipo="erro">{mensagemDeErro(iniciar.error)}</Aviso>}
        </EstadoVazio>
      </Pagina>
    )
  }

  // Só usa a divisão recebida se for mesmo a deste treino.
  const prescricoes = divisao && divisao.id === sessao.divisaoId ? divisao.exercicios : undefined
  const exercicios = montarExerciciosDoTreino(sessao.series ?? [], prescricoes, sugestoes, extras)

  return (
    <Pagina
      titulo={sessao.nome ?? 'Treino'}
      descricao={
        <span className="flex flex-wrap items-center gap-2">
          Começou {formatarHaQuantoTempo(sessao.inicio)} · {sessao.totalSeries ?? 0} séries
          {sessao.deload && <Selo cor="alerta">Deload</Selo>}
        </span>
      }
      acoes={
        <>
          <Botao variante="secundario" onClick={() => setDescartando(true)}>
            <Trash2 className="h-4 w-4" /> Descartar
          </Botao>
          <Botao onClick={() => setFinalizando(true)}>
            <CheckCircle2 className="h-4 w-4" /> Finalizar
          </Botao>
        </>
      }
    >
      {exercicios.length === 0 && <EstadoVazio titulo="Adicione o primeiro exercício deste treino." />}
      {exercicios.map((item) => (
        <CartaoExercicioDoTreino key={item.chave} sessaoId={sessao.id!} item={item} unidade={unidade} />
      ))}
      <Botao variante="secundario" onClick={() => setEscolhendo(true)}>
        <Plus className="h-4 w-4" /> Adicionar exercício
      </Botao>

      <SeletorExercicio
        aberto={escolhendo}
        aoFechar={() => setEscolhendo(false)}
        aoEscolher={(ex) => setExtras((atual) => [...atual, { id: ex.id!, nome: ex.nome ?? '' }])}
      />
      <DialogoFinalizar
        aberto={finalizando}
        aoFechar={() => setFinalizando(false)}
        carregando={finalizar.isPending}
        erro={finalizar.error}
        aoConfirmar={(dados) =>
          finalizar.mutate(
            { id: sessao.id!, ...dados },
            { onSuccess: (fim) => navegar(`/historico/${fim.id}?finalizado=1`, { replace: true }) },
          )
        }
      />
      <DialogoConfirmacao
        aberto={descartando}
        titulo="Descartar treino?"
        textoConfirmar="Descartar"
        perigo
        carregando={descartar.isPending}
        erro={descartar.error}
        aoFechar={() => setDescartando(false)}
        aoConfirmar={() => descartar.mutate(sessao.id!, { onSuccess: () => navegar('/', { replace: true }) })}
      >
        O treino e as {sessao.totalSeries ?? 0} séries registradas serão apagados.
      </DialogoConfirmacao>
    </Pagina>
  )
}
