import { zodResolver } from '@hookform/resolvers/zod'
import { Plus } from 'lucide-react'
import { FormProvider, useFieldArray, useForm } from 'react-hook-form'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { Cartao } from '@/shared/components/ui/Cartao'
import { AreaTexto, Campo, Entrada, Selecao } from '@/shared/components/ui/Campos'
import { aplicarErrosDaApi } from '@/shared/lib/formulario'
import type { UnidadePeso } from '@/shared/lib/peso'
import { OBJETIVOS, opcoes } from '@/shared/lib/rotulos'
import type { Plano } from '../api'
import { useSalvarPlano } from '../hooks'
import { novaDivisao, paraPlanoRequest, schemaPlano, valoresIniciaisPlano, type FormPlano, type FormPlanoEntrada } from '../schemas'
import { EditorDivisao } from './EditorDivisao'

type FormularioPlanoProps = {
  plano?: Plano
  unidade: UnidadePeso
  descansoPadraoSeg?: number
  aoSalvar: (plano: Plano) => void
}

/** Criar ou editar um plano inteiro: dados gerais + divisões + exercícios. Um único "Salvar". */
export function FormularioPlano({ plano, unidade, descansoPadraoSeg, aoSalvar }: FormularioPlanoProps) {
  const salvar = useSalvarPlano()
  const form = useForm<FormPlanoEntrada, unknown, FormPlano>({
    resolver: zodResolver(schemaPlano),
    defaultValues: valoresIniciaisPlano(plano, unidade),
  })
  const { register, control, handleSubmit, setError, formState } = form
  const divisoes = useFieldArray({ control, name: 'divisoes' })
  const { errors } = formState

  function enviar(valores: FormPlano) {
    // Plano novo ganha o id aqui no navegador: dois cliques em "Salvar" não criam dois planos.
    const id = plano?.id ?? crypto.randomUUID()
    salvar.mutate(
      { novo: !plano, corpo: paraPlanoRequest(valores, id, unidade, plano?.versao) },
      { onSuccess: aoSalvar, onError: (erro) => aplicarErrosDaApi(erro, setError) },
    )
  }

  return (
    // FormProvider: os componentes filhos (EditorDivisao, LinhaPrescricao) acessam o mesmo formulário.
    <FormProvider {...form}>
      <form className="flex flex-col gap-4" noValidate onSubmit={handleSubmit(enviar)}>
        <Cartao className="grid gap-3 sm:grid-cols-2">
          <Campo id="plano-nome" rotulo="Nome do plano" erro={errors.nome?.message}>
            <Entrada id="plano-nome" placeholder="Ex.: Hipertrofia ABC" {...register('nome')} />
          </Campo>
          <Campo id="plano-objetivo" rotulo="Objetivo">
            <Selecao id="plano-objetivo" {...register('objetivo')}>
              {opcoes(OBJETIVOS).map((o) => (
                <option key={o.valor} value={o.valor}>
                  {o.rotulo}
                </option>
              ))}
            </Selecao>
          </Campo>
          <Campo id="plano-inicio" rotulo="Início (opcional)" erro={errors.dataInicio?.message}>
            <Entrada id="plano-inicio" type="date" {...register('dataInicio')} />
          </Campo>
          <Campo id="plano-fim" rotulo="Fim (opcional)" erro={errors.dataFim?.message}>
            <Entrada id="plano-fim" type="date" {...register('dataFim')} />
          </Campo>
          <Campo
            id="plano-deload"
            rotulo="Semanas até o deload (opcional)"
            erro={errors.semanasAteDeload?.message}
            dica="De 2 a 16. A tela Hoje avisa quando chegar a hora de aliviar."
          >
            <Entrada id="plano-deload" inputMode="numeric" {...register('semanasAteDeload')} />
          </Campo>
          <Campo id="plano-descricao" rotulo="Descrição (opcional)" erro={errors.descricao?.message} className="sm:col-span-2">
            <AreaTexto id="plano-descricao" {...register('descricao')} />
          </Campo>
        </Cartao>

        {divisoes.fields.map((campo, i) => (
          <EditorDivisao
            key={campo.id}
            indice={i}
            unidade={unidade}
            descansoPadraoSeg={descansoPadraoSeg}
            aoRemover={divisoes.fields.length > 1 ? () => divisoes.remove(i) : undefined}
          />
        ))}
        {errors.divisoes?.root?.message && <Aviso tipo="erro">{errors.divisoes.root.message}</Aviso>}

        <Botao variante="secundario" disabled={divisoes.fields.length >= 7} onClick={() => divisoes.append(novaDivisao(divisoes.fields.length))}>
          <Plus className="h-4 w-4" /> Adicionar divisão
        </Botao>

        {salvar.isError && <Aviso tipo="erro">{mensagemDeErro(salvar.error)}</Aviso>}
        {Object.keys(errors).length > 0 && <Aviso tipo="alerta">Confira os campos marcados em vermelho.</Aviso>}
        <div className="sticky bottom-0 flex justify-end border-t border-borda bg-fundo/95 py-3">
          <Botao type="submit" carregando={salvar.isPending}>
            Salvar plano
          </Botao>
        </div>
      </form>
    </FormProvider>
  )
}
