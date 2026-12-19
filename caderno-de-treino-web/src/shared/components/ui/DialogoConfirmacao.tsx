import type { ReactNode } from 'react'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from './Aviso'
import { Botao } from './Botao'
import { Dialogo } from './Dialogo'

type DialogoConfirmacaoProps = {
  aberto: boolean
  titulo: string
  /** Texto explicando o que vai acontecer. */
  children: ReactNode
  textoConfirmar: string
  perigo?: boolean
  carregando?: boolean
  erro?: unknown
  aoConfirmar: () => void
  aoFechar: () => void
}

/** "Tem certeza?" antes de ações que não dá para desfazer (excluir, descartar...). */
export function DialogoConfirmacao({
  aberto,
  titulo,
  children,
  textoConfirmar,
  perigo,
  carregando,
  erro,
  aoConfirmar,
  aoFechar,
}: DialogoConfirmacaoProps) {
  return (
    <Dialogo aberto={aberto} aoFechar={aoFechar} titulo={titulo}>
      <div className="flex flex-col gap-4">
        <div className="text-sm">{children}</div>
        {erro != null && <Aviso tipo="erro">{mensagemDeErro(erro)}</Aviso>}
        <div className="flex justify-end gap-2">
          <Botao variante="secundario" onClick={aoFechar}>
            Cancelar
          </Botao>
          <Botao variante={perigo ? 'perigo' : 'primario'} carregando={carregando} onClick={aoConfirmar}>
            {textoConfirmar}
          </Botao>
        </div>
      </div>
    </Dialogo>
  )
}
