import { Plus } from 'lucide-react'
import { useState } from 'react'
import { useNavigate } from 'react-router'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Botao } from '@/shared/components/ui/Botao'
import { Dialogo } from '@/shared/components/ui/Dialogo'
import { BuscaDeExercicios } from '../components/BuscaDeExercicios'
import { FormularioExercicio } from '../components/FormularioExercicio'

/** /exercicios — catálogo com filtros e criação de exercício personalizado. */
export function ExerciciosPage() {
  const [criando, setCriando] = useState(false)
  const navegar = useNavigate()

  return (
    <Pagina
      titulo="Exercícios"
      descricao="Catálogo de exercícios. Crie os seus se faltar algum."
      acoes={
        <Botao onClick={() => setCriando(true)}>
          <Plus className="h-4 w-4" /> Novo exercício
        </Botao>
      }
    >
      <BuscaDeExercicios />
      <Dialogo aberto={criando} aoFechar={() => setCriando(false)} titulo="Novo exercício">
        <FormularioExercicio
          aoCancelar={() => setCriando(false)}
          aoSalvar={(exercicio) => {
            setCriando(false)
            navegar(`/exercicios/${exercicio.id}`)
          }}
        />
      </Dialogo>
    </Pagina>
  )
}
