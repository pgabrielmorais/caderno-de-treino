import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { AreaTexto, Campo, Selecao } from '@/shared/components/ui/Campos'
import { Dialogo } from '@/shared/components/ui/Dialogo'
import { z } from '@/shared/lib/validacao'
import { schemaFinalizar } from '../schemas'

type DialogoFinalizarProps = {
  aberto: boolean
  aoFechar: () => void
  carregando?: boolean
  erro?: unknown
  aoConfirmar: (dados: { rpeSessao?: number; observacao?: string }) => void
}

/** Finalizar o treino: nota de esforço (1 a 10) e observação, ambas opcionais. */
export function DialogoFinalizar({ aberto, aoFechar, carregando, erro, aoConfirmar }: DialogoFinalizarProps) {
  const { register, handleSubmit } = useForm<z.input<typeof schemaFinalizar>, unknown, z.output<typeof schemaFinalizar>>({
    resolver: zodResolver(schemaFinalizar),
    defaultValues: { rpeSessao: '', observacao: '' },
  })

  return (
    <Dialogo aberto={aberto} aoFechar={aoFechar} titulo="Finalizar treino">
      <form className="flex flex-col gap-3" noValidate onSubmit={handleSubmit(aoConfirmar)}>
        <Campo id="rpe" rotulo="Quão pesado foi o treino? (1 = muito leve, 10 = máximo)">
          <Selecao id="rpe" {...register('rpeSessao')}>
            <option value="">Não informar</option>
            {Array.from({ length: 10 }, (_, i) => i + 1).map((n) => (
              <option key={n} value={n}>
                {n}
              </option>
            ))}
          </Selecao>
        </Campo>
        <Campo id="observacao" rotulo="Observação (opcional)">
          <AreaTexto id="observacao" placeholder="Ex.: dormi mal, ombro incomodou..." {...register('observacao')} />
        </Campo>
        {erro != null && <Aviso tipo="erro">{mensagemDeErro(erro)}</Aviso>}
        <div className="flex justify-end gap-2">
          <Botao variante="secundario" onClick={aoFechar}>
            Voltar
          </Botao>
          <Botao type="submit" carregando={carregando}>
            Finalizar
          </Botao>
        </div>
      </form>
    </Dialogo>
  )
}
