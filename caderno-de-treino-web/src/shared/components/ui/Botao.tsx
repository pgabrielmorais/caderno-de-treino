import type { VariantProps } from 'class-variance-authority'
import type { ComponentProps } from 'react'
import { cn } from '@/shared/lib/utils'
import { estilosBotao } from './estilosBotao'

/** Botão padrão do site. <Botao variante="perigo" tamanho="pequeno">Excluir</Botao> */
type BotaoProps = ComponentProps<'button'> & VariantProps<typeof estilosBotao> & { carregando?: boolean }

export function Botao({ className, variante, tamanho, carregando, disabled, children, type, ...props }: BotaoProps) {
  return (
    <button
      // type="button" por padrão: sem isso, todo botão dentro de <form> enviaria o formulário.
      type={type ?? 'button'}
      className={cn(estilosBotao({ variante, tamanho }), className)}
      disabled={disabled || carregando}
      aria-busy={carregando || undefined}
      {...props}
    >
      {carregando && <span className="h-4 w-4 animate-spin rounded-full border-2 border-current border-t-transparent" />}
      {children}
    </button>
  )
}

