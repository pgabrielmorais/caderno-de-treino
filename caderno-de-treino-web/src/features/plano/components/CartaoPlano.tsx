import { Link } from 'react-router'
import { Botao } from '@/shared/components/ui/Botao'
import { Cartao } from '@/shared/components/ui/Cartao'
import { Selo } from '@/shared/components/ui/Selo'
import { OBJETIVOS } from '@/shared/lib/rotulos'
import type { PlanoResumo } from '../api'

type CartaoPlanoProps = { plano: PlanoResumo; aoAtivar: (id: string) => void; ativando?: boolean }

export function CartaoPlano({ plano, aoAtivar, ativando }: CartaoPlanoProps) {
  return (
    <Cartao className={plano.ativo ? 'border-primaria ring-1 ring-primaria' : undefined}>
      <div className="flex flex-wrap items-start justify-between gap-2">
        <div>
          <Link to={`/planos/${plano.id}`} className="text-lg font-semibold hover:text-primaria hover:underline">
            {plano.nome}
          </Link>
          <p className="text-sm text-suave">
            {plano.objetivo && OBJETIVOS[plano.objetivo]} · {plano.divisoes?.join(', ') || 'sem divisões'}
          </p>
        </div>
        {plano.ativo ? (
          <Selo cor="primaria">Ativo</Selo>
        ) : (
          <Botao variante="secundario" tamanho="pequeno" carregando={ativando} onClick={() => aoAtivar(plano.id!)}>
            Ativar
          </Botao>
        )}
      </div>
    </Cartao>
  )
}
