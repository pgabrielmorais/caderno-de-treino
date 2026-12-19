import { cva, type VariantProps } from 'class-variance-authority'
import type { ComponentProps } from 'react'
import { cn } from '@/shared/lib/utils'

const estilosAviso = cva('rounded-lg border px-3 py-2 text-sm', {
  variants: {
    tipo: {
      erro: 'border-perigo/40 bg-perigo/10 text-perigo',
      sucesso: 'border-sucesso/40 bg-sucesso/10 text-sucesso',
      alerta: 'border-alerta/40 bg-alerta/10 text-alerta',
      info: 'border-primaria/30 bg-destaque text-texto',
    },
  },
  defaultVariants: { tipo: 'info' },
})

/** Caixa de mensagem. Erros usam role="alert" para o leitor de tela anunciar na hora. */
export function Aviso({ className, tipo, ...props }: ComponentProps<'div'> & VariantProps<typeof estilosAviso>) {
  return <div role={tipo === 'erro' ? 'alert' : 'status'} className={cn(estilosAviso({ tipo }), className)} {...props} />
}
