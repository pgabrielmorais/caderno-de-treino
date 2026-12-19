import { Dialogo } from '@/shared/components/ui/Dialogo'
import type { Exercicio } from '../api'
import { BuscaDeExercicios } from './BuscaDeExercicios'

type SeletorExercicioProps = {
  aberto: boolean
  aoFechar: () => void
  aoEscolher: (exercicio: Exercicio) => void
}

/** Janela para escolher um exercício do catálogo (editor de plano e treino livre). */
export function SeletorExercicio({ aberto, aoFechar, aoEscolher }: SeletorExercicioProps) {
  return (
    <Dialogo aberto={aberto} aoFechar={aoFechar} titulo="Escolher exercício" className="max-w-2xl">
      <BuscaDeExercicios
        prefixo="seletor"
        aoEscolher={(exercicio) => {
          aoEscolher(exercicio)
          aoFechar()
        }}
      />
    </Dialogo>
  )
}
