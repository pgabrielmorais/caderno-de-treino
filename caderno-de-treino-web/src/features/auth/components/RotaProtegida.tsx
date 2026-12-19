import { Navigate, Outlet, useLocation, useSearchParams } from 'react-router'
import { Carregando } from '@/shared/components/ui/Estados'
import { useSessao } from '../contextoSessao'

/**
 * Envolve as rotas que exigem login. Sem sessão → /entrar?voltar=/endereco-original,
 * para voltar ao mesmo lugar depois de entrar.
 */
export function RotaProtegida() {
  const { estado } = useSessao()
  const local = useLocation()

  if (estado === 'verificando') return <Carregando texto="Verificando sua sessão..." />
  if (estado === 'deslogado') {
    const voltar = encodeURIComponent(local.pathname + local.search)
    return <Navigate to={`/entrar?voltar=${voltar}`} replace />
  }
  return <Outlet />
}

/**
 * Telas de login/cadastro: quem já está logado vai para o endereço de ?voltar= (ou para o início).
 * É assim que, depois de entrar, a pessoa volta para onde estava.
 */
export function RotaPublica() {
  const { estado } = useSessao()
  const [parametros] = useSearchParams()
  if (estado === 'verificando') return <Carregando texto="Verificando sua sessão..." />
  if (estado === 'logado') return <Navigate to={destinoSeguro(parametros.get('voltar'))} replace />
  return <Outlet />
}

/** Só aceita endereços do próprio site ("/planos"), nunca de outro ("//site-malicioso.com"). */
function destinoSeguro(voltar: string | null) {
  return voltar && voltar.startsWith('/') && !voltar.startsWith('//') ? voltar : '/'
}
