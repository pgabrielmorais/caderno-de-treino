import type { ComponentProps, ReactNode } from 'react'
import { cn } from '@/shared/lib/utils'

/** Classes comuns a todos os campos (input, select, textarea). */
const classesDeCampo =
  'w-full rounded-lg border border-borda bg-superficie px-3 text-sm text-texto placeholder:text-suave ' +
  'focus:border-primaria focus:outline-2 focus:outline-primaria/30 disabled:opacity-60 ' +
  'aria-invalid:border-perigo'

export function Entrada({ className, ...props }: ComponentProps<'input'>) {
  return <input className={cn(classesDeCampo, 'h-10', className)} {...props} />
}

export function AreaTexto({ className, ...props }: ComponentProps<'textarea'>) {
  return <textarea className={cn(classesDeCampo, 'min-h-20 py-2', className)} {...props} />
}

export function Selecao({ className, ...props }: ComponentProps<'select'>) {
  return <select className={cn(classesDeCampo, 'h-10', className)} {...props} />
}

export function Rotulo({ className, ...props }: ComponentProps<'label'>) {
  return <label className={cn('text-sm font-medium', className)} {...props} />
}

type CampoProps = {
  /** id do input: liga o <label> ao campo (clicar no texto foca o campo; leitor de tela lê o rótulo). */
  id: string
  rotulo: string
  erro?: string
  dica?: string
  className?: string
  children: ReactNode
}

/** Rótulo + campo + mensagem de erro, sempre no mesmo formato. */
export function Campo({ id, rotulo, erro, dica, className, children }: CampoProps) {
  return (
    <div className={cn('flex flex-col gap-1', className)}>
      <Rotulo htmlFor={id}>{rotulo}</Rotulo>
      {children}
      {dica && !erro && <p className="text-xs text-suave">{dica}</p>}
      {erro && (
        <p className="text-xs text-perigo" role="alert">
          {erro}
        </p>
      )}
    </div>
  )
}

/** Caixa de seleção com texto ao lado. */
export function CaixaDeMarcar({ id, rotulo, className, ...props }: ComponentProps<'input'> & { id: string; rotulo: string }) {
  return (
    <label htmlFor={id} className={cn('inline-flex cursor-pointer items-center gap-2 text-sm', className)}>
      <input id={id} type="checkbox" className="h-4 w-4 accent-primaria" {...props} />
      {rotulo}
    </label>
  )
}
