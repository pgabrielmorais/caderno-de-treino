import { Plus, Trash2 } from 'lucide-react'
import { useState } from 'react'
import { useFieldArray, useFormContext } from 'react-hook-form'
import { SeletorExercicio } from '@/features/exercicio'
import { Botao } from '@/shared/components/ui/Botao'
import { Cartao } from '@/shared/components/ui/Cartao'
import { Campo, Entrada } from '@/shared/components/ui/Campos'
import type { UnidadePeso } from '@/shared/lib/peso'
import { DIAS_SEMANA, DIAS_SEMANA_CURTOS, opcoes } from '@/shared/lib/rotulos'
import { cn } from '@/shared/lib/utils'
import { novaPrescricao, type FormPlano, type FormPlanoEntrada } from '../schemas'
import { LinhaPrescricao } from './LinhaPrescricao'

type EditorDivisaoProps = {
  indice: number
  unidade: UnidadePeso
  descansoPadraoSeg?: number
  aoRemover?: () => void
}

/** Uma divisão do plano (Treino A, B...): nome, dias da semana e a lista de exercícios. */
export function EditorDivisao({ indice, unidade, descansoPadraoSeg, aoRemover }: EditorDivisaoProps) {
  const { control, register, formState } = useFormContext<FormPlanoEntrada, unknown, FormPlano>()
  // useFieldArray: lista editável dentro do formulário (adicionar, remover, mover).
  const exercicios = useFieldArray({ control, name: `divisoes.${indice}.exercicios` })
  const [escolhendo, setEscolhendo] = useState(false)
  const [arrastando, setArrastando] = useState<number | null>(null)
  const [alcaSegura, setAlcaSegura] = useState(false)
  const erros = formState.errors.divisoes?.[indice]

  return (
    <Cartao className="flex flex-col gap-4">
      <div className="flex items-end gap-2">
        <Campo id={`d${indice}-nome`} rotulo="Nome da divisão" erro={erros?.nome?.message} className="flex-1">
          <Entrada id={`d${indice}-nome`} {...register(`divisoes.${indice}.nome`)} />
        </Campo>
        {aoRemover && (
          <Botao variante="fantasma" tamanho="icone" aria-label="Remover divisão" onClick={aoRemover}>
            <Trash2 className="h-4 w-4 text-perigo" />
          </Botao>
        )}
      </div>

      <fieldset>
        <legend className="mb-1 text-sm font-medium">Dias da semana (opcional — sem dias, segue o rodízio)</legend>
        <div className="flex flex-wrap gap-1">
          {opcoes(DIAS_SEMANA).map((o) => (
            <label
              key={o.valor}
              title={o.rotulo}
              className="cursor-pointer rounded-lg border border-borda px-2.5 py-1 text-xs has-checked:border-primaria has-checked:bg-primaria has-checked:text-primaria-texto"
            >
              <input
                type="checkbox"
                value={o.valor}
                aria-label={o.rotulo}
                className="sr-only"
                {...register(`divisoes.${indice}.diasSemana`)}
              />
              {DIAS_SEMANA_CURTOS[o.valor]}
            </label>
          ))}
        </div>
      </fieldset>

      <ol className="flex flex-col gap-3">
        {exercicios.fields.map((campo, i) => (
          <li
            key={campo.id}
            draggable={alcaSegura}
            onDragStart={() => setArrastando(i)}
            onDragOver={(e) => e.preventDefault()}
            onDrop={() => {
              if (arrastando !== null && arrastando !== i) exercicios.move(arrastando, i)
              setArrastando(null)
              setAlcaSegura(false)
            }}
            onDragEnd={() => {
              setArrastando(null)
              setAlcaSegura(false)
            }}
            className={cn('rounded-lg border border-borda p-3', arrastando === i && 'opacity-50')}
          >
            <LinhaPrescricao
              divisao={indice}
              indice={i}
              total={exercicios.fields.length}
              unidade={unidade}
              aoMover={exercicios.move}
              aoRemover={() => exercicios.remove(i)}
              aoSegurarAlca={setAlcaSegura}
            />
          </li>
        ))}
      </ol>
      {erros?.exercicios?.root?.message || erros?.exercicios?.message ? (
        <p className="text-xs text-perigo" role="alert">
          {erros.exercicios.root?.message ?? erros.exercicios.message}
        </p>
      ) : null}

      <Botao variante="secundario" onClick={() => setEscolhendo(true)} disabled={exercicios.fields.length >= 20}>
        <Plus className="h-4 w-4" /> Adicionar exercício
      </Botao>
      <SeletorExercicio
        aberto={escolhendo}
        aoFechar={() => setEscolhendo(false)}
        aoEscolher={(exercicio) => exercicios.append(novaPrescricao(exercicio, descansoPadraoSeg))}
      />
    </Cartao>
  )
}
