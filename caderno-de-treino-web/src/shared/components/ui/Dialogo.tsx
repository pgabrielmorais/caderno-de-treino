import { X } from 'lucide-react'
import { useEffect, useRef, type ReactNode } from 'react'
import { cn } from '@/shared/lib/utils'

type DialogoProps = {
  aberto: boolean
  aoFechar: () => void
  titulo: string
  children: ReactNode
  className?: string
}

/**
 * Janela por cima da página (modal). Usa o <dialog> nativo do navegador, que já cuida do
 * teclado: Esc fecha e o Tab fica preso dentro da janela enquanto ela está aberta.
 */
export function Dialogo({ aberto, aoFechar, titulo, children, className }: DialogoProps) {
  const ref = useRef<HTMLDialogElement>(null)

  useEffect(() => {
    const dialogo = ref.current
    if (!dialogo) return
    if (aberto && !dialogo.open) dialogo.showModal()
    if (!aberto && dialogo.open) dialogo.close()
  }, [aberto])

  return (
    <dialog
      ref={ref}
      onClose={aoFechar}
      aria-labelledby="titulo-dialogo"
      className={cn(
        'm-auto w-[calc(100%-2rem)] max-w-lg rounded-xl border border-borda bg-superficie p-0 text-texto shadow-xl',
        'backdrop:bg-black/50',
        className,
      )}
    >
      {aberto && (
        <div className="flex max-h-[85vh] flex-col">
          <div className="flex items-center justify-between border-b border-borda px-4 py-3">
            <h2 id="titulo-dialogo" className="text-base font-semibold">
              {titulo}
            </h2>
            <button
              type="button"
              onClick={aoFechar}
              aria-label="Fechar"
              className="cursor-pointer rounded p-1 text-suave hover:bg-destaque"
            >
              <X className="h-5 w-5" />
            </button>
          </div>
          <div className="overflow-y-auto p-4">{children}</div>
        </div>
      )}
    </dialog>
  )
}
