import type { ReactNode } from 'react'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Cartao, TituloCartao } from '@/shared/components/ui/Cartao'
import { Carregando, ErroAoCarregar } from '@/shared/components/ui/Estados'
import { ExcluirConta } from '../components/ExcluirConta'
import { FormularioPerfil } from '../components/FormularioPerfil'
import { FormularioSenha } from '../components/FormularioSenha'
import { useUsuario } from '../hooks'

type ConfiguracoesPageProps = {
  /** Seção de lembretes (feature notificacao), encaixada pelo app/rotas.tsx. */
  lembretes?: ReactNode
}

/** /configuracoes — perfil, senha, lembretes e excluir conta. */
export function ConfiguracoesPage({ lembretes }: ConfiguracoesPageProps) {
  const consulta = useUsuario()
  if (consulta.isPending) return <Carregando />
  if (consulta.isError) return <ErroAoCarregar erro={consulta.error} aoTentarDeNovo={() => consulta.refetch()} />

  return (
    <Pagina titulo="Configurações">
      <div className="grid gap-4 lg:grid-cols-2">
        <Cartao className="flex flex-col gap-3">
          <TituloCartao>Perfil</TituloCartao>
          <FormularioPerfil usuario={consulta.data} />
        </Cartao>
        <Cartao className="flex flex-col gap-3">
          <TituloCartao>Trocar senha</TituloCartao>
          <FormularioSenha />
        </Cartao>
      </div>
      {lembretes}
      <Cartao className="flex flex-col gap-3 border-perigo/40">
        <TituloCartao className="text-perigo">Excluir conta</TituloCartao>
        <ExcluirConta />
      </Cartao>
    </Pagina>
  )
}
