import { Dumbbell } from 'lucide-react'
import type { ReactNode } from 'react'
import { Cartao } from '@/shared/components/ui/Cartao'

/** Moldura das telas de login, cadastro e senha: cartão centralizado com o nome do site. */
export function LayoutPublico({ titulo, children }: { titulo: string; children: ReactNode }) {
  return (
    <main className="flex min-h-screen items-center justify-center p-4">
      <div className="flex w-full max-w-sm flex-col gap-4">
        <p className="flex items-center justify-center gap-2 text-lg font-bold text-primaria">
          <Dumbbell className="h-6 w-6" aria-hidden /> Caderno de Treino
        </p>
        <Cartao className="flex flex-col gap-4 p-6">
          <h1 className="text-xl font-semibold">{titulo}</h1>
          {children}
        </Cartao>
      </div>
    </main>
  )
}
