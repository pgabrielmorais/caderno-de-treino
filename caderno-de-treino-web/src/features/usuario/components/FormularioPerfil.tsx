import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { Campo, Entrada, Selecao } from '@/shared/components/ui/Campos'
import { aplicarErrosDaApi } from '@/shared/lib/formulario'
import type { Usuario } from '../api'
import { useAtualizarUsuario } from '../hooks'
import { schemaPerfil, type FormPerfil, type FormPerfilEntrada } from '../schemas'

/** Nome, unidade de peso (kg/lb) e descanso padrão entre séries. */
export function FormularioPerfil({ usuario }: { usuario: Usuario }) {
  const atualizar = useAtualizarUsuario()
  const { register, handleSubmit, setError, formState } = useForm<FormPerfilEntrada, unknown, FormPerfil>({
    resolver: zodResolver(schemaPerfil),
    defaultValues: {
      nome: usuario.nome ?? '',
      unidadePeso: usuario.unidadePeso ?? 'KG',
      descansoPadraoSeg: usuario.descansoPadraoSeg ?? 90,
    },
  })
  const { errors } = formState

  return (
    <form
      className="flex flex-col gap-3"
      noValidate
      onSubmit={handleSubmit((dados) => atualizar.mutate(dados, { onError: (e) => aplicarErrosDaApi(e, setError) }))}
    >
      <Campo id="perfil-email" rotulo="E-mail">
        <Entrada id="perfil-email" value={usuario.email ?? ''} disabled readOnly />
      </Campo>
      <Campo id="perfil-nome" rotulo="Nome" erro={errors.nome?.message}>
        <Entrada id="perfil-nome" autoComplete="name" {...register('nome')} />
      </Campo>
      <div className="grid gap-3 sm:grid-cols-2">
        <Campo id="perfil-unidade" rotulo="Unidade de peso">
          <Selecao id="perfil-unidade" {...register('unidadePeso')}>
            <option value="KG">Quilos (kg)</option>
            <option value="LB">Libras (lb)</option>
          </Selecao>
        </Campo>
        <Campo id="perfil-descanso" rotulo="Descanso padrão (segundos)" erro={errors.descansoPadraoSeg?.message} dica="Usado em exercícios novos do plano.">
          <Entrada id="perfil-descanso" inputMode="numeric" {...register('descansoPadraoSeg')} />
        </Campo>
      </div>
      {atualizar.isError && <Aviso tipo="erro">{mensagemDeErro(atualizar.error)}</Aviso>}
      {atualizar.isSuccess && <Aviso tipo="sucesso">Perfil salvo.</Aviso>}
      <Botao type="submit" carregando={atualizar.isPending} className="self-end">
        Salvar perfil
      </Botao>
    </form>
  )
}
