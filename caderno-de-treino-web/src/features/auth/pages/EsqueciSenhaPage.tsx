import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { Campo, Entrada } from '@/shared/components/ui/Campos'
import { LayoutPublico } from '../components/LayoutPublico'
import { usePedirRedefinicaoDeSenha } from '../hooks'
import { schemaEsqueciSenha } from '../schemas'

/**
 * /esqueci-senha — pede o link de redefinição.
 * A resposta é sempre a mesma, exista ou não o e-mail: assim ninguém descobre quem tem conta.
 */
export function EsqueciSenhaPage() {
  const pedir = usePedirRedefinicaoDeSenha()
  const { register, handleSubmit, formState } = useForm<{ email: string }>({
    resolver: zodResolver(schemaEsqueciSenha),
  })

  return (
    <LayoutPublico titulo="Esqueci minha senha">
      {pedir.isSuccess ? (
        <Aviso tipo="sucesso">
          Se o e-mail estiver cadastrado, enviamos um link para criar uma senha nova. Confira sua caixa de entrada.
        </Aviso>
      ) : (
        <form className="flex flex-col gap-3" noValidate onSubmit={handleSubmit((dados) => pedir.mutate(dados))}>
          <p className="text-sm text-suave">Informe seu e-mail e enviaremos um link para criar uma senha nova.</p>
          {pedir.isError && <Aviso tipo="erro">{mensagemDeErro(pedir.error)}</Aviso>}
          <Campo id="email" rotulo="E-mail" erro={formState.errors.email?.message}>
            <Entrada id="email" type="email" autoComplete="email" {...register('email')} />
          </Campo>
          <Botao type="submit" carregando={pedir.isPending}>
            Enviar link
          </Botao>
        </form>
      )}
      <Link to="/entrar" className="text-center text-sm text-primaria hover:underline">
        Voltar para o login
      </Link>
    </LayoutPublico>
  )
}
