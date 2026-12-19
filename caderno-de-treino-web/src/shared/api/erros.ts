/**
 * Erro padrão de qualquer chamada à API.
 *
 * A API sempre responde erros no formato ProblemDetail (RFC 9457):
 *   { "status": 400, "title": "Dados inválidos", "detail": "...", "erros": { "nome": "não pode ficar em branco" } }
 * Aqui isso vira um objeto com nomes em português e fácil de usar nas telas.
 */
export class ErroDaApi extends Error {
  readonly status: number
  readonly titulo: string
  readonly detalhe?: string
  /** Mensagem por campo: { "divisoes[0].nome": "não deve estar em branco" } */
  readonly erros: Record<string, string>
  /** Só no 429: quantos segundos esperar (cabeçalho Retry-After). */
  readonly tentarDepoisSeg?: number

  constructor(dados: {
    status: number
    titulo: string
    detalhe?: string
    erros?: Record<string, string>
    tentarDepoisSeg?: number
  }) {
    super(dados.detalhe ?? dados.titulo)
    this.name = 'ErroDaApi'
    this.status = dados.status
    this.titulo = dados.titulo
    this.detalhe = dados.detalhe
    this.erros = dados.erros ?? {}
    this.tentarDepoisSeg = dados.tentarDepoisSeg
  }
}

type ProblemDetail = { status?: number; title?: string; detail?: string; erros?: Record<string, string> }

const TITULOS_PADRAO: Record<number, string> = {
  400: 'Dados inválidos',
  401: 'Não autenticado',
  403: 'Sem permissão',
  404: 'Não encontrado',
  409: 'Conflito',
  422: 'Não foi possível concluir',
  429: 'Muitas tentativas',
  503: 'Serviço indisponível',
}

/** Monta o ErroDaApi a partir da resposta HTTP e do corpo já lido (pode vir vazio). */
export function criarErroDaApi(resposta: Response, corpo: unknown): ErroDaApi {
  const problema: ProblemDetail = corpo && typeof corpo === 'object' ? (corpo as ProblemDetail) : {}
  const retryAfter = Number(resposta.headers.get('Retry-After'))
  return new ErroDaApi({
    status: resposta.status,
    titulo: problema.title ?? TITULOS_PADRAO[resposta.status] ?? 'Erro inesperado',
    detalhe: problema.detail,
    erros: problema.erros,
    tentarDepoisSeg: Number.isFinite(retryAfter) && retryAfter > 0 ? retryAfter : undefined,
  })
}

/** Erro de rede: a API está desligada ou não há internet. */
export function erroDeConexao() {
  return new ErroDaApi({
    status: 0,
    titulo: 'Sem conexão',
    detalhe: 'Não foi possível falar com o servidor. Verifique sua internet e tente de novo.',
  })
}

/** Texto amigável para mostrar ao usuário, a partir de qualquer erro. */
export function mensagemDeErro(erro: unknown): string {
  if (erro instanceof ErroDaApi) {
    if (erro.status === 429) {
      const minutos = erro.tentarDepoisSeg ? Math.ceil(erro.tentarDepoisSeg / 60) : null
      return minutos
        ? `Muitas tentativas. Tente de novo em ${minutos} minuto${minutos > 1 ? 's' : ''}.`
        : 'Muitas tentativas. Aguarde um pouco e tente de novo.'
    }
    if (erro.status === 409 && !erro.detalhe) {
      return 'Este registro foi alterado em outro lugar. Recarregue a página e tente de novo.'
    }
    return erro.detalhe ?? erro.titulo
  }
  return 'Algo deu errado. Tente de novo.'
}

export function ehErroDaApi(erro: unknown, status?: number): erro is ErroDaApi {
  return erro instanceof ErroDaApi && (status === undefined || erro.status === status)
}
