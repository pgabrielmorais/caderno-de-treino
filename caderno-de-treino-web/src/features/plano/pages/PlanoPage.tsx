import { ArrowLeft, CheckCircle2, Trash2 } from 'lucide-react'
import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { useUsuario } from '@/features/usuario'
import { ehErroDaApi, mensagemDeErro } from '@/shared/api'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { DialogoConfirmacao } from '@/shared/components/ui/DialogoConfirmacao'
import { Carregando, ErroAoCarregar, EstadoVazio } from '@/shared/components/ui/Estados'
import { Selo } from '@/shared/components/ui/Selo'
import { formatarDataHora } from '@/shared/lib/datas'
import { FormularioPlano } from '../components/FormularioPlano'
import { useAtivarPlano, useExcluirPlano, usePlano } from '../hooks'

/** /planos/:id — ver e editar o plano, ativar e excluir. */
export function PlanoPage() {
  const { id = '' } = useParams()
  const navegar = useNavigate()
  const consulta = usePlano(id)
  const usuario = useUsuario()
  const ativar = useAtivarPlano()
  const excluir = useExcluirPlano()
  const [confirmando, setConfirmando] = useState(false)
  const [salvo, setSalvo] = useState(false)

  if (consulta.isPending || usuario.isPending) return <Carregando />
  if (ehErroDaApi(consulta.error, 404)) return <EstadoVazio titulo="Plano não encontrado." />
  if (consulta.isError) return <ErroAoCarregar erro={consulta.error} aoTentarDeNovo={() => consulta.refetch()} />
  const plano = consulta.data

  return (
    <Pagina
      titulo={plano.nome ?? 'Plano'}
      descricao={
        <span className="flex flex-wrap items-center gap-2">
          <Link to="/planos" className="inline-flex items-center gap-1 text-primaria hover:underline">
            <ArrowLeft className="h-3 w-3" /> Planos
          </Link>
          {plano.ativo && <Selo cor="primaria">Ativo</Selo>}
          <span>Atualizado em {formatarDataHora(plano.atualizadoEm)}</span>
        </span>
      }
      acoes={
        <>
          {!plano.ativo && (
            <Botao variante="secundario" carregando={ativar.isPending} onClick={() => ativar.mutate(id)}>
              <CheckCircle2 className="h-4 w-4" /> Ativar
            </Botao>
          )}
          <Botao variante="secundario" onClick={() => setConfirmando(true)}>
            <Trash2 className="h-4 w-4" /> Excluir
          </Botao>
        </>
      }
    >
      {ativar.isError && <Aviso tipo="erro">{mensagemDeErro(ativar.error)}</Aviso>}
      {salvo && <Aviso tipo="sucesso">Plano salvo.</Aviso>}
      {/* key = versao: depois de salvar, o formulário recomeça com os dados (e a versão) novos. */}
      <FormularioPlano
        key={plano.versao}
        plano={plano}
        unidade={usuario.data?.unidadePeso ?? 'KG'}
        descansoPadraoSeg={usuario.data?.descansoPadraoSeg}
        aoSalvar={() => setSalvo(true)}
      />
      <DialogoConfirmacao
        aberto={confirmando}
        titulo="Excluir plano?"
        textoConfirmar="Excluir"
        perigo
        carregando={excluir.isPending}
        erro={excluir.error}
        aoFechar={() => setConfirmando(false)}
        aoConfirmar={() => excluir.mutate(id, { onSuccess: () => navegar('/planos', { replace: true }) })}
      >
        O plano “{plano.nome}” será excluído. Os treinos já registrados continuam no histórico.
      </DialogoConfirmacao>
    </Pagina>
  )
}
