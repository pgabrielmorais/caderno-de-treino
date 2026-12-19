import { cva, type VariantProps } from 'class-variance-authority'
import type { ComponentProps } from 'react'
import { cn } from '@/shared/lib/utils'

const estilosSelo = cva('inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium', {
  variants: {
    cor: {
      neutro: 'bg-borda text-texto',
      primaria: 'bg-primaria text-primaria-texto',
      sucesso: 'bg-sucesso/15 text-sucesso',
      alerta: 'bg-alerta/15 text-alerta',
      perigo: 'bg-perigo/15 text-perigo',
    },
  },
  defaultVariants: { cor: 'neutro' },
})

/** Etiqueta pequena: "Ativo", "Personalizado", "Deload"... */
export function Selo({ className, cor, ...props }: ComponentProps<'span'> & VariantProps<typeof estilosSelo>) {
  return <span className={cn(estilosSelo({ cor }), className)} {...props} />
}
