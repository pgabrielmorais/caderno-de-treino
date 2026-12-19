import { ArrowLeft, Pencil, Trash2 } from 'lucide-react'
import { useState, type ReactNode } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { ehErroDaApi } from '@/shared/api'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Botao } from '@/shared/components/ui/Botao'
import { Cartao, TituloCartao } from '@/shared/components/ui/Cartao'
import { Dialogo } from '@/shared/components/ui/Dialogo'
import { DialogoConfirmacao } from '@/shared/components/ui/DialogoConfirmacao'
import { Carregando, ErroAoCarregar, EstadoVazio } from '@/shared/components/ui/Estados'
import { Selo } from '@/shared/components/ui/Selo'
import { EQUIPAMENTOS, GRUPOS_MUSCULARES, TIPOS_EXERCICIO } from '@/shared/lib/rotulos'
import { FormularioExercicio } from '../components/FormularioExercicio'
import { UltimaExecucao } from '../components/UltimaExecucao'
import { useDesativarExercicio, useExercicio } from '../hooks'

type ExercicioPageProps = {
  /** Espaço para o gráfico de evolução (vem da feature estatistica, montado em app/rotas.tsx). */
  grafico?: (exercicioId: string) => ReactNode
}

/** /exercicios/:id — detalhe, última execução e evolução. */
export function ExercicioPage({ grafico }: ExercicioPageProps) {
  const { id = '' } = useParams()
  const navegar = useNavigate()
  const consulta = useExercicio(id)
  const desativar = useDesativarExercicio()
  const [editando, setEditando] = useState(false)
  const [confirmando, setConfirmando] = useState(false)

  if (consulta.isPending) return <Carregando />
  if (ehErroDaApi(consulta.error, 404)) {
    return <EstadoVazio titulo="Exercício não encontrado." />
  }
  if (consulta.isError) return <ErroAoCarregar erro={consulta.error} aoTentarDeNovo={() => consulta.refetch()} />
  const exercicio = consulta.data

  return (
    <Pagina
      titulo={exercicio.nome ?? 'Exercício'}
      descricao={
        <Link to="/exercicios" className="inline-flex items-center gap-1 text-primaria hover:underline">
          <ArrowLeft className="h-3 w-3" /> Catálogo
        </Link>
      }
      acoes={
        exercicio.personalizado &&
        exercicio.ativo !== false && (
          <>
            <Botao variante="secundario" onClick={() => setEditando(true)}>
              <Pencil className="h-4 w-4" /> Editar
            </Botao>
            <Botao variante="secundario" onClick={() => setConfirmando(true)}>
              <Trash2 className="h-4 w-4" /> Desativar
            </Botao>
          </>
        )
      }
    >
      <div className="grid gap-4 md:grid-cols-2">
        <Cartao className="flex flex-col gap-2 text-sm">
          <TituloCartao>Sobre</TituloCartao>
          <div className="flex flex-wrap gap-2">
            {exercicio.personalizado && <Selo cor="primaria">Personalizado</Selo>}
            {exercicio.ativo === false && <Selo cor="alerta">Inativo</Selo>}
            {exercicio.equipamento && <Selo>{EQUIPAMENTOS[exercicio.equipamento]}</Selo>}
            {exercicio.tipo && <Selo>{TIPOS_EXERCICIO[exercicio.tipo]}</Selo>}
          </div>
          <p>
            <span className="text-suave">Principais: </span>
            {(exercicio.gruposPrincipais ?? []).map((g) => GRUPOS_MUSCULARES[g]).join(', ') || '—'}
          </p>
          {!!exercicio.gruposSecundarios?.length && (
            <p>
              <span className="text-suave">Secundários: </span>
              {exercicio.gruposSecundarios.map((g) => GRUPOS_MUSCULARES[g]).join(', ')}
            </p>
          )}
          {exercicio.instrucoes && <p className="whitespace-pre-line">{exercicio.instrucoes}</p>}
        </Cartao>
        <Cartao className="flex flex-col gap-2">
          <TituloCartao>Última vez</TituloCartao>
          <UltimaExecucao exercicioId={id} />
        </Cartao>
      </div>
      {grafico?.(id)}

      <Dialogo aberto={editando} aoFechar={() => setEditando(false)} titulo="Editar exercício">
        <FormularioExercicio
          exercicio={exercicio}
          aoCancelar={() => setEditando(false)}
          aoSalvar={() => setEditando(false)}
        />
      </Dialogo>
      <DialogoConfirmacao
        aberto={confirmando}
        titulo="Desativar exercício?"
        textoConfirmar="Desativar"
        perigo
        carregando={desativar.isPending}
        erro={desativar.error}
        aoFechar={() => setConfirmando(false)}
        aoConfirmar={() => desativar.mutate(id, { onSuccess: () => navegar('/exercicios') })}
      >
        Ele some do catálogo e não pode mais ser usado em planos novos. Os treinos antigos continuam com ele.
      </DialogoConfirmacao>
    </Pagina>
  )
}
