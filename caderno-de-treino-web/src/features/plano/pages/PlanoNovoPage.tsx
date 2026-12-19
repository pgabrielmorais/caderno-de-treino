import { useNavigate } from 'react-router'
import { useUsuario } from '@/features/usuario'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Carregando } from '@/shared/components/ui/Estados'
import { FormularioPlano } from '../components/FormularioPlano'

/** /planos/novo */
export function PlanoNovoPage() {
  const navegar = useNavigate()
  const usuario = useUsuario()
  if (usuario.isPending) return <Carregando />

  return (
    <Pagina titulo="Novo plano" descricao="Monte as divisões (A, B, C...) e os exercícios de cada uma.">
      <FormularioPlano
        unidade={usuario.data?.unidadePeso ?? 'KG'}
        descansoPadraoSeg={usuario.data?.descansoPadraoSeg}
        aoSalvar={(plano) => navegar(`/planos/${plano.id}`, { replace: true })}
      />
    </Pagina>
  )
}
