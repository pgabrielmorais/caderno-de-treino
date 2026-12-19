import { Play } from 'lucide-react'
import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { usePlanoAtivo } from '@/features/plano'
import { useIniciarSessao, useSessaoEmAndamento } from '@/features/sessao'
import { useUnidadePeso } from '@/features/usuario'
import { mensagemDeErro } from '@/shared/api'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { CaixaDeMarcar, Campo, Selecao } from '@/shared/components/ui/Campos'
import { Carregando, ErroAoCarregar, EstadoVazio } from '@/shared/components/ui/Estados'
import { classesDeBotao } from '@/shared/components/ui/estilosBotao'
import { formatarDataCurta } from '@/shared/lib/datas'
import { MOTIVOS_TREINO } from '@/shared/lib/rotulos'
import { ListaSugestoes } from '../components/ListaSugestoes'
import { useTreinoDoDia } from '../hooks'

/** / — tela inicial "Hoje": qual treino fazer, cargas sugeridas e o botão de começar. */
export function HojePage() {
  const navegar = useNavigate()
  const unidade = useUnidadePeso()
  const [divisaoEscolhida, setDivisaoEscolhida] = useState<string>()
  const [deload, setDeload] = useState<boolean>()
  const consulta = useTreinoDoDia(divisaoEscolhida)
  const plano = usePlanoAtivo()
  const emAndamento = useSessaoEmAndamento()
  const iniciar = useIniciarSessao()

  if (consulta.isPending) return <Carregando />
  if (consulta.isError) return <ErroAoCarregar erro={consulta.error} aoTentarDeNovo={() => consulta.refetch()} />
  const treino = consulta.data
  const sessaoAberta = treino.sessaoEmAndamentoId ?? emAndamento.data?.id
  const comoDeload = deload ?? !!treino.deloadRecomendado

  function comecar(divisaoId?: string) {
    iniciar.mutate(
      { id: crypto.randomUUID(), divisaoId, deload: divisaoId ? comoDeload : false },
      { onSuccess: () => navegar('/treino') },
    )
  }

  const botaoTreinoLivre = (
    <Botao variante="secundario" carregando={iniciar.isPending && !iniciar.variables?.divisaoId} onClick={() => comecar()}>
      Treino livre
    </Botao>
  )

  if (treino.motivo === 'SEM_PLANO_ATIVO') {
    return (
      <Pagina titulo="Hoje">
        <EstadoVazio titulo="Você ainda não tem um plano ativo.">
          <p className="text-sm text-suave">Monte um plano para receber o treino do dia e as cargas sugeridas.</p>
          <div className="flex flex-wrap justify-center gap-2">
            <Link to="/planos/novo" className={classesDeBotao()}>
              Criar plano
            </Link>
            {sessaoAberta ? (
              <Link to="/treino" className={classesDeBotao({ variante: 'secundario' })}>
                Continuar treino
              </Link>
            ) : (
              botaoTreinoLivre
            )}
          </div>
        </EstadoVazio>
      </Pagina>
    )
  }

  return (
    <Pagina
      titulo={treino.divisao?.nome ? `Hoje: ${treino.divisao.nome}` : 'Hoje'}
      descricao={`${formatarDataCurta(treino.data)} · ${treino.planoNome ?? ''}`}
    >
      {treino.motivo && <Aviso>{MOTIVOS_TREINO[treino.motivo]}</Aviso>}
      {treino.deloadRecomendado && (
        <Aviso tipo="alerta">
          <strong>Deload recomendado.</strong> {treino.motivoDeload}
        </Aviso>
      )}

      <div className="flex flex-wrap items-end gap-3">
        <Campo id="hoje-divisao" rotulo="Treinar outra divisão" className="min-w-48">
          <Selecao id="hoje-divisao" value={treino.divisao?.id ?? ''} onChange={(e) => setDivisaoEscolhida(e.target.value || undefined)}>
            {!treino.divisao && <option value="">Escolha...</option>}
            {(plano.data?.divisoes ?? []).map((d) => (
              <option key={d.id} value={d.id}>
                {d.nome}
              </option>
            ))}
          </Selecao>
        </Campo>
        {!sessaoAberta && treino.divisao && (
          <CaixaDeMarcar id="hoje-deload" rotulo="Fazer como deload (cargas mais leves)" checked={comoDeload} onChange={(e) => setDeload(e.target.checked)} />
        )}
      </div>

      {treino.divisao ? <ListaSugestoes treino={treino} unidade={unidade} /> : <EstadoVazio titulo="Dia de descanso. Se quiser treinar, escolha uma divisão acima." />}

      {iniciar.isError && <Aviso tipo="erro">{mensagemDeErro(iniciar.error)}</Aviso>}
      <div className="flex flex-wrap gap-2">
        {sessaoAberta ? (
          <Link to="/treino" className={classesDeBotao()}>
            <Play className="h-4 w-4" /> Continuar treino
          </Link>
        ) : (
          <>
            {treino.divisao && (
              <Botao carregando={iniciar.isPending && !!iniciar.variables?.divisaoId} onClick={() => comecar(treino.divisao?.id)}>
                <Play className="h-4 w-4" /> Começar treino
              </Botao>
            )}
            {botaoTreinoLivre}
          </>
        )}
      </div>
    </Pagina>
  )
}
