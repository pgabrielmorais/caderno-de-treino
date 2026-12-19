import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { Campo, Entrada } from '@/shared/components/ui/Campos'
import { LayoutPublico } from '../components/LayoutPublico'
import { useEntrar } from '../hooks'
import { schemaEntrar, type FormEntrar } from '../schemas'

/** /entrar — login com e-mail e senha. Após 5 erros em 15 min a API responde 429. */
export function EntrarPage() {
  const entrar = useEntrar()
  const { register, handleSubmit, formState } = useForm<FormEntrar>({ resolver: zodResolver(schemaEntrar) })
  const { errors } = formState

  return (
    <LayoutPublico titulo="Entrar">
      <form className="flex flex-col gap-3" noValidate onSubmit={handleSubmit((dados) => entrar.mutate(dados))}>
        {entrar.isError && <Aviso tipo="erro">{mensagemDeErro(entrar.error)}</Aviso>}
        <Campo id="email" rotulo="E-mail" erro={errors.email?.message}>
          <Entrada id="email" type="email" autoComplete="email" aria-invalid={!!errors.email} {...register('email')} />
        </Campo>
        <Campo id="senha" rotulo="Senha" erro={errors.senha?.message}>
          <Entrada
            id="senha"
            type="password"
            autoComplete="current-password"
            aria-invalid={!!errors.senha}
            {...register('senha')}
          />
        </Campo>
        <Botao type="submit" carregando={entrar.isPending}>
          Entrar
        </Botao>
      </form>
      <div className="flex flex-col gap-1 text-center text-sm">
        <Link to="/esqueci-senha" className="text-primaria hover:underline">
          Esqueci minha senha
        </Link>
        <p className="text-suave">
          Não tem conta?{' '}
          <Link to="/cadastro" className="text-primaria hover:underline">
            Criar conta
          </Link>
        </p>
      </div>
    </LayoutPublico>
  )
}
