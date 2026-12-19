/**
 * Mapa "endereço → página" (React Router). Lista completa em docs/FUNCIONALIDADES.md, seção 1.
 * Rotas públicas ficam sob <RotaPublica>; as logadas sob <RotaProtegida> + <Layout> (menu).
 */
import { createBrowserRouter } from 'react-router'
import {
  CadastroPage,
  EntrarPage,
  EsqueciSenhaPage,
  RedefinirSenhaPage,
  RotaProtegida,
  RotaPublica,
} from '@/features/auth'
import { ExercicioPage, ExerciciosPage } from '@/features/exercicio'
import { PlanoNovoPage, PlanoPage, PlanosPage } from '@/features/plano'
import { HojePage } from '@/features/progressao'
import { HistoricoDetalhePage, HistoricoPage } from '@/features/sessao'
import { GraficoEvolucao, ProgressoPage, RecordesDaSessao } from '@/features/estatistica'
import { CorpoPage } from '@/features/corpo'
import { ConfiguracaoLembretes } from '@/features/notificacao'
import { ConfiguracoesPage } from '@/features/usuario'
import { Layout } from './Layout'
import { PaginaNaoEncontrada } from './PaginaNaoEncontrada'
import { TreinoComSugestoes } from './TreinoComSugestoes'

export const roteador = createBrowserRouter([
  {
    element: <RotaPublica />,
    children: [
      { path: '/entrar', element: <EntrarPage /> },
      { path: '/cadastro', element: <CadastroPage /> },
      { path: '/esqueci-senha', element: <EsqueciSenhaPage /> },
    ],
  },
  // Fica fora de <RotaPublica>: o link do e-mail precisa abrir mesmo se houver alguém logado.
  { path: '/redefinir-senha', element: <RedefinirSenhaPage /> },
  {
    element: <RotaProtegida />,
    children: [
      {
        element: <Layout />,
        children: [
          { path: '/', element: <HojePage /> },
          { path: '/treino', element: <TreinoComSugestoes /> },
          { path: '/historico', element: <HistoricoPage /> },
          { path: '/historico/:id', element: <HistoricoDetalhePage recordes={(id) => <RecordesDaSessao sessaoId={id} />} /> },
          { path: '/exercicios', element: <ExerciciosPage /> },
          { path: '/exercicios/:id', element: <ExercicioPage grafico={(id) => <GraficoEvolucao exercicioId={id} />} /> },
          { path: '/planos', element: <PlanosPage /> },
          { path: '/planos/novo', element: <PlanoNovoPage /> },
          { path: '/planos/:id', element: <PlanoPage /> },
          { path: '/progresso', element: <ProgressoPage /> },
          { path: '/corpo', element: <CorpoPage /> },
          { path: '/configuracoes', element: <ConfiguracoesPage lembretes={<ConfiguracaoLembretes />} /> },
          { path: '*', element: <PaginaNaoEncontrada /> },
        ],
      },
    ],
  },
])
