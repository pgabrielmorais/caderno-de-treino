import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { useSessao } from '@/features/auth'
import { ehErroDaApi, mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { Campo, Entrada } from '@/shared/components/ui/Campos'
import { useAlterarSenha } from '../hooks'
import { schemaSenha, type FormSenha } from '../schemas'

/**
 * Trocar a senha. A API encerra TODAS as sessões (inclusive esta), então em seguida
 * saímos e a pessoa entra de novo com a senha nova.
 */
export function FormularioSenha() {
  const alterar = useAlterarSenha()
  const { encerrarSessao } = useSessao()
  const { register, handleSubmit, setError, formState } = useForm<FormSenha>({ resolver: zodResolver(schemaSenha) })
  const { errors } = formState

  function enviar({ senhaAtual, novaSenha }: FormSenha) {
    alterar.mutate(
      { senhaAtual, novaSenha },
      {
        onSuccess: () => encerrarSessao(),
        onError: (erro) => {
          if (ehErroDaApi(erro, 422)) setError('senhaAtual', { message: 'Senha atual incorreta' })
        },
      },
    )
  }

  return (
    <form className="flex flex-col gap-3" noValidate onSubmit={handleSubmit(enviar)}>
      <p className="text-sm text-suave">Depois de trocar, você sai de todos os aparelhos e entra de novo com a senha nova.</p>
      <Campo id="senha-atual" rotulo="Senha atual" erro={errors.senhaAtual?.message}>
        <Entrada id="senha-atual" type="password" autoComplete="current-password" {...register('senhaAtual')} />
      </Campo>
      <div className="grid gap-3 sm:grid-cols-2">
        <Campo id="senha-nova" rotulo="Senha nova" erro={errors.novaSenha?.message}>
          <Entrada id="senha-nova" type="password" autoComplete="new-password" {...register('novaSenha')} />
        </Campo>
        <Campo id="senha-confirmacao" rotulo="Repita a senha nova" erro={errors.confirmacao?.message}>
          <Entrada id="senha-confirmacao" type="password" autoComplete="new-password" {...register('confirmacao')} />
        </Campo>
      </div>
      {alterar.isError && !ehErroDaApi(alterar.error, 422) && <Aviso tipo="erro">{mensagemDeErro(alterar.error)}</Aviso>}
      <Botao type="submit" carregando={alterar.isPending} className="self-end">
        Trocar senha
      </Botao>
    </form>
  )
}
