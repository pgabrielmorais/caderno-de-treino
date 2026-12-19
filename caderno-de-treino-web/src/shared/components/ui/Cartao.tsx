import type { ComponentProps } from 'react'
import { cn } from '@/shared/lib/utils'

export function Cartao({ className, ...props }: ComponentProps<'div'>) {
  return <div className={cn('rounded-xl border border-borda bg-superficie p-4 shadow-sm', className)} {...props} />
}

export function TituloCartao({ className, ...props }: ComponentProps<'h2'>) {
  return <h2 className={cn('text-base font-semibold', className)} {...props} />
}
