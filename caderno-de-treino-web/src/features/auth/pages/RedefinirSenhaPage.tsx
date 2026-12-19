import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Link, useSearchParams } from 'react-router'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { Campo, Entrada } from '@/shared/components/ui/Campos'
import { LayoutPublico } from '../components/LayoutPublico'
import { useRedefinirSenha } from '../hooks'
import { schemaRedefinirSenha } from '../schemas'

/** /redefinir-senha?token=... — aberto pelo link do e-mail. */
export function RedefinirSenhaPage() {
  const [parametros] = useSearchParams()
  const token = parametros.get('token') ?? ''
  const redefinir = useRedefinirSenha()
  const { register, handleSubmit, formState } = useForm<{ novaSenha: string; confirmacao: string }>({
    resolver: zodResolver(schemaRedefinirSenha),
  })
  const { errors } = formState

  if (!token) {
    return (
      <LayoutPublico titulo="Link inválido">
        <Aviso tipo="erro">Este link não tem o código de redefinição. Peça um novo.</Aviso>
        <Link to="/esqueci-senha" className="text-center text-sm text-primaria hover:underline">
          Pedir novo link
        </Link>
      </LayoutPublico>
    )
  }

  return (
    <LayoutPublico titulo="Criar senha nova">
      {redefinir.isSuccess ? (
        <>
          <Aviso tipo="sucesso">Senha alterada! Agora é só entrar com a senha nova.</Aviso>
          <Link to="/entrar" className="text-center text-sm text-primaria hover:underline">
            Ir para o login
          </Link>
        </>
      ) : (
        <form
          className="flex flex-col gap-3"
          noValidate
          onSubmit={handleSubmit(({ novaSenha }) => redefinir.mutate({ token, novaSenha }))}
        >
          {redefinir.isError && <Aviso tipo="erro">{mensagemDeErro(redefinir.error)}</Aviso>}
          <Campo id="novaSenha" rotulo="Senha nova" erro={errors.novaSenha?.message} dica="Pelo menos 8 caracteres.">
            <Entrada id="novaSenha" type="password" autoComplete="new-password" {...register('novaSenha')} />
          </Campo>
          <Campo id="confirmacao" rotulo="Repita a senha nova" erro={errors.confirmacao?.message}>
            <Entrada id="confirmacao" type="password" autoComplete="new-password" {...register('confirmacao')} />
          </Campo>
          <Botao type="submit" carregando={redefinir.isPending}>
            Salvar senha
          </Botao>
        </form>
      )}
    </LayoutPublico>
  )
}
