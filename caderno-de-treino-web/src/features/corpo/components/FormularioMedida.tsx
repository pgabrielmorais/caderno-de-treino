import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { Campo, Entrada } from '@/shared/components/ui/Campos'
import { hojeISO } from '@/shared/lib/datas'
import { aplicarErrosDaApi } from '@/shared/lib/formulario'
import { siglaUnidade, type UnidadePeso } from '@/shared/lib/peso'
import type { Medida } from '../api'
import { useSalvarMedida } from '../hooks'
import { CAMPOS_CM, paraMedidaRequest, schemaMedida, valoresIniciaisMedida, type FormMedida, type FormMedidaEntrada } from '../schemas'

type FormularioMedidaProps = { medida?: Medida; unidade: UnidadePeso; aoSalvar: () => void }

/** Registrar ou corrigir a medição de um dia. Tudo opcional, mas pelo menos um valor. */
export function FormularioMedida({ medida, unidade, aoSalvar }: FormularioMedidaProps) {
  const salvar = useSalvarMedida()
  const { register, handleSubmit, setError, formState } = useForm<FormMedidaEntrada, unknown, FormMedida>({
    resolver: zodResolver(schemaMedida),
    defaultValues: valoresIniciaisMedida(medida, unidade, hojeISO()),
  })
  const { errors } = formState

  function enviar(form: FormMedida) {
    const id = medida?.id ?? crypto.randomUUID()
    salvar.mutate(
      { nova: !medida, corpo: paraMedidaRequest(form, id, unidade) },
      { onSuccess: aoSalvar, onError: (e) => aplicarErrosDaApi(e, setError) },
    )
  }

  return (
    <form className="flex flex-col gap-3" noValidate onSubmit={handleSubmit(enviar)}>
      <div className="grid grid-cols-2 gap-3">
        <Campo id="medida-data" rotulo="Data" erro={errors.data?.message} className="col-span-2 sm:col-span-1">
          <Entrada id="medida-data" type="date" {...register('data')} />
        </Campo>
        <Campo id="medida-peso" rotulo={`Peso (${siglaUnidade(unidade)})`} erro={errors.peso?.message}>
          <Entrada id="medida-peso" inputMode="decimal" {...register('peso')} />
        </Campo>
        <Campo id="medida-gordura" rotulo="Gordura (%)" erro={errors.gorduraPct?.message}>
          <Entrada id="medida-gordura" inputMode="decimal" {...register('gorduraPct')} />
        </Campo>
        {CAMPOS_CM.map(([campo, rotulo]) => (
          <Campo key={campo} id={`medida-${campo}`} rotulo={`${rotulo} (cm)`} erro={errors[campo]?.message}>
            <Entrada id={`medida-${campo}`} inputMode="decimal" {...register(campo)} />
          </Campo>
        ))}
        <Campo id="medida-obs" rotulo="Observação" erro={errors.observacao?.message} className="col-span-2">
          <Entrada id="medida-obs" {...register('observacao')} />
        </Campo>
      </div>
      {salvar.isError && <Aviso tipo="erro">{mensagemDeErro(salvar.error)}</Aviso>}
      <Botao type="submit" carregando={salvar.isPending} className="self-end">
        Salvar
      </Botao>
    </form>
  )
}
