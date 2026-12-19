import { ArrowDown, ArrowUp, GripVertical, Trash2 } from 'lucide-react'
import { useFormContext } from 'react-hook-form'
import { Botao } from '@/shared/components/ui/Botao'
import { Campo, Entrada, Selecao } from '@/shared/components/ui/Campos'
import { siglaUnidade, type UnidadePeso } from '@/shared/lib/peso'
import { METODOS, opcoes } from '@/shared/lib/rotulos'
import type { FormPlano, FormPlanoEntrada } from '../schemas'

type LinhaPrescricaoProps = {
  divisao: number
  indice: number
  total: number
  unidade: UnidadePeso
  aoMover: (de: number, para: number) => void
  aoRemover: () => void
  /** Liga o "arrastar" só enquanto a alça (⋮⋮) está pressionada, para não atrapalhar os campos. */
  aoSegurarAlca: (segurando: boolean) => void
}

/** Um exercício dentro da divisão: séries, faixa de reps, carga, descanso, RIR, método... */
export function LinhaPrescricao({ divisao, indice, total, unidade, aoMover, aoRemover, aoSegurarAlca }: LinhaPrescricaoProps) {
  const { register, watch, formState } = useFormContext<FormPlanoEntrada, unknown, FormPlano>()
  const base = `divisoes.${divisao}.exercicios.${indice}` as const
  const erros = formState.errors.divisoes?.[divisao]?.exercicios?.[indice]
  const id = (campo: string) => `d${divisao}-e${indice}-${campo}`
  const nome = watch(`${base}.exercicioNome`)

  return (
    <div className="flex flex-col gap-3">
      <div className="flex items-center gap-2">
        <span
          className="cursor-grab touch-none text-suave"
          aria-hidden
          onPointerDown={() => aoSegurarAlca(true)}
          onPointerUp={() => aoSegurarAlca(false)}
        >
          <GripVertical className="h-5 w-5" />
        </span>
        <p className="flex-1 font-medium">
          {indice + 1}. {nome}
        </p>
        <Botao variante="fantasma" tamanho="icone" aria-label={`Subir ${nome}`} disabled={indice === 0} onClick={() => aoMover(indice, indice - 1)}>
          <ArrowUp className="h-4 w-4" />
        </Botao>
        <Botao
          variante="fantasma"
          tamanho="icone"
          aria-label={`Descer ${nome}`}
          disabled={indice === total - 1}
          onClick={() => aoMover(indice, indice + 1)}
        >
          <ArrowDown className="h-4 w-4" />
        </Botao>
        <Botao variante="fantasma" tamanho="icone" aria-label={`Remover ${nome}`} onClick={aoRemover}>
          <Trash2 className="h-4 w-4 text-perigo" />
        </Botao>
      </div>
      <div className="grid grid-cols-2 gap-2 sm:grid-cols-4 lg:grid-cols-8">
        <Campo id={id('series')} rotulo="Séries" erro={erros?.series?.message}>
          <Entrada id={id('series')} inputMode="numeric" {...register(`${base}.series`)} />
        </Campo>
        <Campo id={id('repsMin')} rotulo="Reps mín." erro={erros?.repsMin?.message}>
          <Entrada id={id('repsMin')} inputMode="numeric" {...register(`${base}.repsMin`)} />
        </Campo>
        <Campo id={id('repsMax')} rotulo="Reps máx." erro={erros?.repsMax?.message}>
          <Entrada id={id('repsMax')} inputMode="numeric" {...register(`${base}.repsMax`)} />
        </Campo>
        <Campo id={id('carga')} rotulo={`Carga (${siglaUnidade(unidade)})`} erro={erros?.carga?.message}>
          <Entrada id={id('carga')} inputMode="decimal" placeholder="—" {...register(`${base}.carga`)} />
        </Campo>
        <Campo id={id('descanso')} rotulo="Descanso (s)" erro={erros?.descansoSeg?.message}>
          <Entrada id={id('descanso')} inputMode="numeric" {...register(`${base}.descansoSeg`)} />
        </Campo>
        <Campo id={id('rir')} rotulo="RIR alvo" erro={erros?.rirAlvo?.message}>
          <Entrada id={id('rir')} inputMode="numeric" placeholder="—" {...register(`${base}.rirAlvo`)} />
        </Campo>
        <Campo id={id('incremento')} rotulo={`Incremento (${siglaUnidade(unidade)})`} erro={erros?.incremento?.message}>
          <Entrada id={id('incremento')} inputMode="decimal" placeholder="auto" {...register(`${base}.incremento`)} />
        </Campo>
        <Campo id={id('metodo')} rotulo="Método">
          <Selecao id={id('metodo')} {...register(`${base}.metodo`)}>
            {opcoes(METODOS).map((o) => (
              <option key={o.valor} value={o.valor}>
                {o.rotulo}
              </option>
            ))}
          </Selecao>
        </Campo>
      </div>
      <div className="grid gap-2 sm:grid-cols-[8rem_1fr]">
        <Campo id={id('conjugado')} rotulo="Conjugado nº" erro={erros?.grupoConjugado?.message} dica="Mesmo nº = bi-set">
          <Entrada id={id('conjugado')} inputMode="numeric" placeholder="—" {...register(`${base}.grupoConjugado`)} />
        </Campo>
        <Campo id={id('obs')} rotulo="Observação" erro={erros?.observacao?.message}>
          <Entrada id={id('obs')} placeholder="Ex.: pegada fechada" {...register(`${base}.observacao`)} />
        </Campo>
      </div>
    </div>
  )
}
