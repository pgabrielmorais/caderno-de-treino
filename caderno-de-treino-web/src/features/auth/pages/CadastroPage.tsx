import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { Campo, Entrada } from '@/shared/components/ui/Campos'
import { aplicarErrosDaApi } from '@/shared/lib/formulario'
import { LayoutPublico } from '../components/LayoutPublico'
import { useRegistrar } from '../hooks'
import { schemaCadastro, type FormCadastro } from '../schemas'

/** /cadastro — cria a conta e já entra logado (a API devolve os tokens). */
export function CadastroPage() {
  const registrar = useRegistrar()
  const { register, handleSubmit, setError, formState } = useForm<FormCadastro>({
    resolver: zodResolver(schemaCadastro),
  })
  const { errors } = formState

  function enviar({ nome, email, senha }: FormCadastro) {
    // Se a API recusar um campo (ex.: e-mail já usado), a mensagem aparece embaixo dele.
    registrar.mutate({ nome, email, senha }, { onError: (erro) => aplicarErrosDaApi(erro, setError) })
  }

  return (
    <LayoutPublico titulo="Criar conta">
      <form className="flex flex-col gap-3" noValidate onSubmit={handleSubmit(enviar)}>
        {registrar.isError && <Aviso tipo="erro">{mensagemDeErro(registrar.error)}</Aviso>}
        <Campo id="nome" rotulo="Nome" erro={errors.nome?.message}>
          <Entrada id="nome" autoComplete="name" aria-invalid={!!errors.nome} {...register('nome')} />
        </Campo>
        <Campo id="email" rotulo="E-mail" erro={errors.email?.message}>
          <Entrada id="email" type="email" autoComplete="email" aria-invalid={!!errors.email} {...register('email')} />
        </Campo>
        <Campo id="senha" rotulo="Senha" erro={errors.senha?.message} dica="Pelo menos 8 caracteres.">
          <Entrada
            id="senha"
            type="password"
            autoComplete="new-password"
            aria-invalid={!!errors.senha}
            {...register('senha')}
          />
        </Campo>
        <Campo id="confirmacao" rotulo="Repita a senha" erro={errors.confirmacao?.message}>
          <Entrada
            id="confirmacao"
            type="password"
            autoComplete="new-password"
            aria-invalid={!!errors.confirmacao}
            {...register('confirmacao')}
          />
        </Campo>
        <Botao type="submit" carregando={registrar.isPending}>
          Criar conta
        </Botao>
      </form>
      <p className="text-center text-sm text-suave">
        Já tem conta?{' '}
        <Link to="/entrar" className="text-primaria hover:underline">
          Entrar
        </Link>
      </p>
    </LayoutPublico>
  )
}
