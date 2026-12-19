import type { ReactNode } from 'react'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from './Aviso'
import { Botao } from './Botao'

/** Indicador de "carregando dados". */
export function Carregando({ texto = 'Carregando...' }: { texto?: string }) {
  return (
    <div className="flex items-center gap-2 py-8 text-sm text-suave" role="status">
      <span className="h-4 w-4 animate-spin rounded-full border-2 border-primaria border-t-transparent" />
      {texto}
    </div>
  )
}

/** Mensagem de erro ao buscar dados, com botão para tentar de novo. */
export function ErroAoCarregar({ erro, aoTentarDeNovo }: { erro: unknown; aoTentarDeNovo?: () => void }) {
  return (
    <Aviso tipo="erro" className="flex flex-wrap items-center justify-between gap-2">
      <span>{mensagemDeErro(erro)}</span>
      {aoTentarDeNovo && (
        <Botao variante="secundario" tamanho="pequeno" onClick={aoTentarDeNovo}>
          Tentar de novo
        </Botao>
      )}
    </Aviso>
  )
}

/** Lista vazia: explica o que falta e (opcional) oferece a ação. */
export function EstadoVazio({ titulo, children }: { titulo: string; children?: ReactNode }) {
  return (
    <div className="flex flex-col items-center gap-3 rounded-xl border border-dashed border-borda px-4 py-10 text-center">
      <p className="font-medium">{titulo}</p>
      {children}
    </div>
  )
}
