import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { Campo, Entrada, Selecao } from '@/shared/components/ui/Campos'
import { siglaUnidade, type UnidadePeso } from '@/shared/lib/peso'
import { TIPOS_SERIE, opcoes } from '@/shared/lib/rotulos'
import { schemaSerie, type FormSerie, type FormSerieEntrada } from '../schemas'

type FormularioSerieProps = {
  /** Prefixo dos ids dos campos (há um formulário por exercício na mesma tela). */
  prefixo: string
  valoresIniciais: FormSerieEntrada
  unidade: UnidadePeso
  textoBotao: string
  carregando?: boolean
  erro?: unknown
  /** Carga na unidade do usuário; quem chama converte para kg. */
  aoEnviar: (serie: FormSerie) => void
}

/** Reps, carga, RIR e tipo de uma série. Usado para registrar e para corrigir. */
export function FormularioSerie({ prefixo, valoresIniciais, unidade, textoBotao, carregando, erro, aoEnviar }: FormularioSerieProps) {
  const { register, handleSubmit, formState } = useForm<FormSerieEntrada, unknown, FormSerie>({
    resolver: zodResolver(schemaSerie),
    defaultValues: valoresIniciais,
  })
  const { errors } = formState
  const id = (campo: string) => `${prefixo}-${campo}`

  return (
    <form noValidate onSubmit={handleSubmit(aoEnviar)} className="flex flex-col gap-2">
      <div className="grid grid-cols-2 items-start gap-2 sm:grid-cols-[1fr_1fr_1fr_1.3fr_auto]">
        <Campo id={id('reps')} rotulo="Reps" erro={errors.reps?.message}>
          <Entrada id={id('reps')} inputMode="numeric" {...register('reps')} />
        </Campo>
        <Campo id={id('carga')} rotulo={`Carga (${siglaUnidade(unidade)})`} erro={errors.carga?.message}>
          <Entrada id={id('carga')} inputMode="decimal" {...register('carga')} />
        </Campo>
        <Campo id={id('rir')} rotulo="RIR" erro={errors.rir?.message}>
          <Entrada id={id('rir')} inputMode="numeric" placeholder="—" {...register('rir')} />
        </Campo>
        <Campo id={id('tipo')} rotulo="Tipo">
          <Selecao id={id('tipo')} {...register('tipo')}>
            {opcoes(TIPOS_SERIE).map((o) => (
              <option key={o.valor} value={o.valor}>
                {o.rotulo}
              </option>
            ))}
          </Selecao>
        </Campo>
        <Botao type="submit" carregando={carregando} className="col-span-2 sm:col-span-1 sm:mt-6">
          {textoBotao}
        </Botao>
      </div>
      {erro != null && <Aviso tipo="erro">{mensagemDeErro(erro)}</Aviso>}
    </form>
  )
}
