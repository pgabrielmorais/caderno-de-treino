import { Cartao, TituloCartao } from '@/shared/components/ui/Cartao'
import { Carregando, ErroAoCarregar } from '@/shared/components/ui/Estados'
import { fusoDoNavegador } from '@/shared/lib/datas'
import { useLembretes, usePreferencias } from '../hooks'
import { AvisoInatividade } from './AvisoInatividade'
import { LinhaLembrete } from './LinhaLembrete'

/**
 * Seção "Lembretes" das configurações. Os avisos chegam por push no app do celular;
 * no navegador, por enquanto, só dá para configurar (Web Push fica para depois).
 */
export function ConfiguracaoLembretes() {
  const lembretes = useLembretes()
  const preferencias = usePreferencias()

  return (
    <Cartao className="flex flex-col gap-4">
      <div>
        <TituloCartao>Lembretes de treino</TituloCartao>
        <p className="text-sm text-suave">
          Chegam como notificação no app do celular. Horários no seu fuso ({fusoDoNavegador()}).
        </p>
      </div>
      {lembretes.isPending ? (
        <Carregando />
      ) : lembretes.isError ? (
        <ErroAoCarregar erro={lembretes.error} aoTentarDeNovo={() => lembretes.refetch()} />
      ) : (
        <ul className="flex flex-col gap-2">
          {lembretes.data.map((l) => (
            // key inclui os valores: se a API devolver algo diferente, a linha recomeça com eles.
            <LinhaLembrete key={`${l.id}-${l.diaSemana}-${l.horario}-${l.ativo}`} lembrete={l} />
          ))}
          <LinhaLembrete key={`novo-${lembretes.data.length}`} />
        </ul>
      )}
      <div className="border-t border-borda pt-3">
        <TituloCartao className="mb-2 text-sm">Aviso de inatividade</TituloCartao>
        {preferencias.isPending ? (
          <Carregando />
        ) : preferencias.isError ? (
          <ErroAoCarregar erro={preferencias.error} />
        ) : (
          <AvisoInatividade preferencias={preferencias.data} />
        )}
      </div>
    </Cartao>
  )
}
