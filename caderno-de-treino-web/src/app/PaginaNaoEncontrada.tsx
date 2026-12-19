import { Link } from 'react-router'
import { classesDeBotao } from '@/shared/components/ui/estilosBotao'

/** Qualquer endereço que não existe (e também dados que a API respondeu 404). */
export function PaginaNaoEncontrada() {
  return (
    <div className="flex flex-col items-center gap-4 py-16 text-center">
      <p className="text-5xl font-bold text-primaria">404</p>
      <p>Não encontramos esta página.</p>
      <Link to="/" className={classesDeBotao()}>
        Voltar ao início
      </Link>
    </div>
  )
}
