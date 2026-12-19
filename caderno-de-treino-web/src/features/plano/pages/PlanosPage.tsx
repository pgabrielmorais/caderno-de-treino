import { Plus } from 'lucide-react'
import { Link } from 'react-router'
import { mensagemDeErro } from '@/shared/api'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Carregando, ErroAoCarregar, EstadoVazio } from '@/shared/components/ui/Estados'
import { classesDeBotao } from '@/shared/components/ui/estilosBotao'
import { CartaoPlano } from '../components/CartaoPlano'
import { useAtivarPlano, usePlanos } from '../hooks'

/** /planos — lista dos planos, com o ativo em destaque (e primeiro). */
export function PlanosPage() {
  const consulta = usePlanos()
  const ativar = useAtivarPlano()
  const novo = (
    <Link to="/planos/novo" className={classesDeBotao()}>
      <Plus className="h-4 w-4" /> Novo plano
    </Link>
  )

  return (
    <Pagina titulo="Meus planos" descricao="O plano ativo define o treino sugerido na tela Hoje." acoes={novo}>
      {ativar.isError && <Aviso tipo="erro">{mensagemDeErro(ativar.error)}</Aviso>}
      {consulta.isPending ? (
        <Carregando />
      ) : consulta.isError ? (
        <ErroAoCarregar erro={consulta.error} aoTentarDeNovo={() => consulta.refetch()} />
      ) : consulta.data.length === 0 ? (
        <EstadoVazio titulo="Você ainda não tem planos.">{novo}</EstadoVazio>
      ) : (
        <div className="grid gap-3 md:grid-cols-2">
          {[...consulta.data]
            .sort((a, b) => Number(!!b.ativo) - Number(!!a.ativo))
            .map((plano) => (
              <CartaoPlano
                key={plano.id}
                plano={plano}
                aoAtivar={(id) => ativar.mutate(id)}
                ativando={ativar.isPending && ativar.variables === plano.id}
              />
            ))}
        </div>
      )}
    </Pagina>
  )
}
