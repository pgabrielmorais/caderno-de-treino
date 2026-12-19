/** Porta de entrada de shared/api: o que as features podem importar. */
export { api, dados, dadosOuNulo, semConteudo, renovarSessao, URL_DA_API } from './cliente'
export { ErroDaApi, ehErroDaApi, mensagemDeErro } from './erros'
export { aoPerderSessao, limparTokens, obterRefreshToken, salvarTokens, type Tokens } from './tokens'
export type { Esquemas } from './tipos'
