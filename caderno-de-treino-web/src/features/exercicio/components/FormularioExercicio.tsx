import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { AreaTexto, Campo, Entrada, Selecao } from '@/shared/components/ui/Campos'
import { aplicarErrosDaApi } from '@/shared/lib/formulario'
import { EQUIPAMENTOS, GRUPOS_MUSCULARES, TIPOS_EXERCICIO, opcoes } from '@/shared/lib/rotulos'
import type { Exercicio } from '../api'
import { useSalvarExercicio } from '../hooks'
import {
  paraExercicioRequest,
  schemaExercicio,
  valoresIniciaisExercicio,
  type FormExercicio,
  type FormExercicioEntrada,
} from '../schemas'

type FormularioExercicioProps = {
  /** Sem exercício = criar novo. */
  exercicio?: Exercicio
  aoSalvar: (exercicio: Exercicio) => void
  aoCancelar: () => void
}

/** Criar ou editar um exercício personalizado. */
export function FormularioExercicio({ exercicio, aoSalvar, aoCancelar }: FormularioExercicioProps) {
  const salvar = useSalvarExercicio()
  const { register, handleSubmit, setError, formState } = useForm<FormExercicioEntrada, unknown, FormExercicio>({
    resolver: zodResolver(schemaExercicio),
    defaultValues: valoresIniciaisExercicio(exercicio),
  })
  const { errors } = formState

  function enviar(form: FormExercicio) {
    // Exercício novo ganha o id aqui no navegador: clicar duas vezes em "Salvar" não duplica.
    const id = exercicio?.id ?? crypto.randomUUID()
    salvar.mutate(
      { id, novo: !exercicio, corpo: paraExercicioRequest(form, id, exercicio?.versao) },
      { onSuccess: aoSalvar, onError: (erro) => aplicarErrosDaApi(erro, setError) },
    )
  }

  return (
    <form className="flex flex-col gap-3" noValidate onSubmit={handleSubmit(enviar)}>
      {salvar.isError && <Aviso tipo="erro">{mensagemDeErro(salvar.error)}</Aviso>}
      <Campo id="ex-nome" rotulo="Nome" erro={errors.nome?.message}>
        <Entrada id="ex-nome" aria-invalid={!!errors.nome} {...register('nome')} />
      </Campo>
      <div className="grid gap-3 sm:grid-cols-2">
        <Campo id="ex-equipamento" rotulo="Equipamento">
          <Selecao id="ex-equipamento" {...register('equipamento')}>
            {opcoes(EQUIPAMENTOS).map((o) => (
              <option key={o.valor} value={o.valor}>
                {o.rotulo}
              </option>
            ))}
          </Selecao>
        </Campo>
        <Campo id="ex-tipo" rotulo="Tipo">
          <Selecao id="ex-tipo" {...register('tipo')}>
            {opcoes(TIPOS_EXERCICIO).map((o) => (
              <option key={o.valor} value={o.valor}>
                {o.rotulo}
              </option>
            ))}
          </Selecao>
        </Campo>
      </div>
      {(['gruposPrincipais', 'gruposSecundarios'] as const).map((campo) => (
        <fieldset key={campo} className="flex flex-col gap-2">
          <legend className="mb-1 text-sm font-medium">
            {campo === 'gruposPrincipais' ? 'Grupos principais' : 'Grupos secundários (opcional)'}
          </legend>
          <div className="flex flex-wrap gap-2">
            {opcoes(GRUPOS_MUSCULARES).map((o) => (
              <label
                key={o.valor}
                className="flex cursor-pointer items-center gap-1.5 rounded-full border border-borda px-3 py-1 text-xs has-checked:border-primaria has-checked:bg-destaque"
              >
                {/* Várias caixas com o mesmo nome = o React Hook Form junta os marcados numa lista. */}
                <input type="checkbox" value={o.valor} className="accent-primaria" {...register(campo)} />
                {o.rotulo}
              </label>
            ))}
          </div>
          {errors[campo]?.message && (
            <p className="text-xs text-perigo" role="alert">
              {errors[campo]?.message}
            </p>
          )}
        </fieldset>
      ))}
      <Campo id="ex-instrucoes" rotulo="Instruções (opcional)" erro={errors.instrucoes?.message}>
        <AreaTexto id="ex-instrucoes" {...register('instrucoes')} />
      </Campo>
      <div className="flex justify-end gap-2">
        <Botao variante="secundario" onClick={aoCancelar}>
          Cancelar
        </Botao>
        <Botao type="submit" carregando={salvar.isPending}>
          Salvar
        </Botao>
      </div>
    </form>
  )
}
