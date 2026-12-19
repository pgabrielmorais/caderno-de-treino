import { Plus } from 'lucide-react'
import { useState } from 'react'
import { useUnidadePeso } from '@/features/usuario'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Botao } from '@/shared/components/ui/Botao'
import { Cartao, TituloCartao } from '@/shared/components/ui/Cartao'
import { Dialogo } from '@/shared/components/ui/Dialogo'
import { DialogoConfirmacao } from '@/shared/components/ui/DialogoConfirmacao'
import { Carregando, ErroAoCarregar, EstadoVazio } from '@/shared/components/ui/Estados'
import { formatarData } from '@/shared/lib/datas'
import type { Foto, Medida } from '../api'
import { EnvioDeFoto } from '../components/EnvioDeFoto'
import { FormularioMedida } from '../components/FormularioMedida'
import { GaleriaFotos } from '../components/GaleriaFotos'
import { GraficoPeso } from '../components/GraficoPeso'
import { TabelaMedidas } from '../components/TabelaMedidas'
import { useExcluirFoto, useExcluirMedida, useFotos, useMedidas } from '../hooks'

/** /corpo — peso, medidas e fotos de progresso. */
export function CorpoPage() {
  const unidade = useUnidadePeso()
  const medidas = useMedidas()
  const fotos = useFotos()
  const excluirMedida = useExcluirMedida()
  const excluirFoto = useExcluirFoto()
  // undefined = fechado; null = nova medição; objeto = corrigindo essa medição.
  const [editando, setEditando] = useState<Medida | null>()
  const [medidaExcluir, setMedidaExcluir] = useState<Medida>()
  const [fotoExcluir, setFotoExcluir] = useState<Foto>()

  return (
    <Pagina
      titulo="Corpo"
      descricao="Peso, medidas e fotos para acompanhar a evolução."
      acoes={
        <Botao onClick={() => setEditando(null)}>
          <Plus className="h-4 w-4" /> Registrar medidas
        </Botao>
      }
    >
      {medidas.isPending ? (
        <Carregando />
      ) : medidas.isError ? (
        <ErroAoCarregar erro={medidas.error} aoTentarDeNovo={() => medidas.refetch()} />
      ) : medidas.data.length === 0 ? (
        <EstadoVazio titulo="Nenhuma medição ainda. Registre a primeira!" />
      ) : (
        <>
          <Cartao className="flex flex-col gap-3">
            <TituloCartao>Peso</TituloCartao>
            <GraficoPeso medidas={medidas.data} unidade={unidade} />
          </Cartao>
          <TabelaMedidas medidas={medidas.data} unidade={unidade} aoEditar={setEditando} aoExcluir={setMedidaExcluir} />
        </>
      )}

      <Cartao className="flex flex-col gap-4">
        <TituloCartao>Fotos de progresso</TituloCartao>
        <EnvioDeFoto />
        {fotos.isPending ? (
          <Carregando />
        ) : fotos.isError ? (
          <ErroAoCarregar erro={fotos.error} />
        ) : fotos.data.length > 0 ? (
          <GaleriaFotos fotos={fotos.data} aoExcluir={setFotoExcluir} />
        ) : null}
      </Cartao>

      <Dialogo aberto={editando !== undefined} aoFechar={() => setEditando(undefined)} titulo={editando ? 'Corrigir medição' : 'Registrar medidas'}>
        <FormularioMedida medida={editando ?? undefined} unidade={unidade} aoSalvar={() => setEditando(undefined)} />
      </Dialogo>
      <DialogoConfirmacao
        aberto={!!medidaExcluir}
        titulo="Excluir medição?"
        textoConfirmar="Excluir"
        perigo
        carregando={excluirMedida.isPending}
        erro={excluirMedida.error}
        aoFechar={() => setMedidaExcluir(undefined)}
        aoConfirmar={() => excluirMedida.mutate(medidaExcluir!.id!, { onSuccess: () => setMedidaExcluir(undefined) })}
      >
        A medição de {formatarData(medidaExcluir?.data)} será apagada.
      </DialogoConfirmacao>
      <DialogoConfirmacao
        aberto={!!fotoExcluir}
        titulo="Excluir foto?"
        textoConfirmar="Excluir"
        perigo
        carregando={excluirFoto.isPending}
        erro={excluirFoto.error}
        aoFechar={() => setFotoExcluir(undefined)}
        aoConfirmar={() => excluirFoto.mutate(fotoExcluir!.id!, { onSuccess: () => setFotoExcluir(undefined) })}
      >
        A foto de {formatarData(fotoExcluir?.data)} será apagada.
      </DialogoConfirmacao>
    </Pagina>
  )
}
