/** Chamadas à API do perfil e da conta do usuário logado. */
import { api, dados, semConteudo, type Esquemas } from '@/shared/api'

export type Usuario = Esquemas['UsuarioResponse']

export function buscarUsuario() {
  return dados<Usuario>(api.GET('/api/v1/usuarios/me'))
}

export function atualizarUsuario(corpo: Esquemas['AtualizarUsuarioRequest']) {
  return dados<Usuario>(api.PATCH('/api/v1/usuarios/me', { body: corpo }))
}

/** Troca a senha. A API encerra as sessões dos outros aparelhos. */
export function alterarSenha(corpo: Esquemas['AlterarSenhaRequest']) {
  return semConteudo(api.PUT('/api/v1/usuarios/me/senha', { body: corpo }))
}

/** Exclui a conta e todos os dados. Exige a senha. */
export function excluirConta(corpo: Esquemas['ExcluirContaRequest']) {
  return semConteudo(api.DELETE('/api/v1/usuarios/me', { body: corpo }))
}
