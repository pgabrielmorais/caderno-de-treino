import { useState } from 'react'
import { useSessao } from '@/features/auth'
import { ehErroDaApi } from '@/shared/api'
import { Botao } from '@/shared/components/ui/Botao'
import { Campo, Entrada } from '@/shared/components/ui/Campos'
import { DialogoConfirmacao } from '@/shared/components/ui/DialogoConfirmacao'
import { useExcluirConta } from '../hooks'

/** Excluir a conta: pede confirmação e a senha. Irreversível. */
export function ExcluirConta() {
  const excluir = useExcluirConta()
  const { encerrarSessao } = useSessao()
  const [aberto, setAberto] = useState(false)
  const [senha, setSenha] = useState('')
  const senhaErrada = ehErroDaApi(excluir.error, 422)

  return (
    <div className="flex flex-col gap-3">
      <p className="text-sm text-suave">
        Apaga sua conta e <strong>todos</strong> os dados: planos, treinos, medidas e fotos. Não dá para desfazer.
      </p>
      <Botao variante="perigo" className="self-start" onClick={() => setAberto(true)}>
        Excluir minha conta
      </Botao>
      <DialogoConfirmacao
        aberto={aberto}
        titulo="Excluir conta definitivamente?"
        textoConfirmar="Excluir conta"
        perigo
        carregando={excluir.isPending}
        erro={senhaErrada ? undefined : excluir.error}
        aoFechar={() => {
          setAberto(false)
          setSenha('')
        }}
        aoConfirmar={() => excluir.mutate({ senha }, { onSuccess: () => encerrarSessao() })}
      >
        <div className="flex flex-col gap-3">
          <p>Todos os seus dados serão apagados para sempre. Para confirmar, digite sua senha.</p>
          <Campo id="excluir-senha" rotulo="Senha" erro={senhaErrada ? 'Senha incorreta' : undefined}>
            <Entrada id="excluir-senha" type="password" autoComplete="current-password" value={senha} onChange={(e) => setSenha(e.target.value)} />
          </Campo>
        </div>
      </DialogoConfirmacao>
    </div>
  )
}
