import {
  BarChart3,
  CalendarCheck,
  ClipboardList,
  Dumbbell,
  History,
  LogOut,
  Play,
  Ruler,
  Settings,
} from 'lucide-react'
import { NavLink, Outlet } from 'react-router'
import { useSessao } from '@/features/auth'
import { Botao } from '@/shared/components/ui/Botao'
import { cn } from '@/shared/lib/utils'

/** Itens do menu. Só o app/ conhece todas as features, por isso o menu mora aqui. */
const MENU = [
  { para: '/', rotulo: 'Hoje', icone: CalendarCheck },
  { para: '/treino', rotulo: 'Treino', icone: Play },
  { para: '/historico', rotulo: 'Histórico', icone: History },
  { para: '/planos', rotulo: 'Planos', icone: ClipboardList },
  { para: '/exercicios', rotulo: 'Exercícios', icone: Dumbbell },
  { para: '/progresso', rotulo: 'Progresso', icone: BarChart3 },
  { para: '/corpo', rotulo: 'Corpo', icone: Ruler },
  { para: '/configuracoes', rotulo: 'Configurações', icone: Settings },
]

/**
 * Moldura das páginas logadas: cabeçalho com o menu e, embaixo, a página da rota atual (<Outlet />).
 * No celular o menu vira uma faixa que rola para o lado.
 */
export function Layout() {
  const { encerrarSessao } = useSessao()

  return (
    <div className="min-h-screen">
      <header className="sticky top-0 z-10 border-b border-borda bg-superficie/95 backdrop-blur">
        <div className="mx-auto flex max-w-6xl items-center gap-2 px-4 py-2">
          <NavLink to="/" className="mr-2 flex items-center gap-2 font-bold text-primaria">
            <Dumbbell className="h-5 w-5" aria-hidden />
            <span className="hidden sm:inline">Caderno de Treino</span>
          </NavLink>
          <nav aria-label="Menu principal" className="-mx-1 flex flex-1 gap-1 overflow-x-auto px-1">
            {MENU.map(({ para, rotulo, icone: Icone }) => (
              <NavLink
                key={para}
                to={para}
                end={para === '/'}
                className={({ isActive }) =>
                  cn(
                    'flex shrink-0 items-center gap-1.5 rounded-lg px-2.5 py-1.5 text-sm',
                    isActive ? 'bg-destaque font-semibold text-primaria' : 'text-suave hover:text-texto',
                  )
                }
              >
                <Icone className="h-4 w-4" aria-hidden />
                <span className="hidden md:inline">{rotulo}</span>
                <span className="sr-only md:hidden">{rotulo}</span>
              </NavLink>
            ))}
          </nav>
          <Botao variante="fantasma" tamanho="icone" aria-label="Sair" title="Sair" onClick={() => encerrarSessao()}>
            <LogOut className="h-4 w-4" />
          </Botao>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-4 py-6">
        <Outlet />
      </main>
    </div>
  )
}
