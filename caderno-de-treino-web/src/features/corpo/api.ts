/** Chamadas à API de medidas corporais e fotos de progresso. */
import { api, dados, semConteudo, type Esquemas } from '@/shared/api'

export type Medida = Esquemas['MedidaResponse']
export type MedidaRequest = Esquemas['MedidaRequest']
export type Foto = Esquemas['FotoResponse']
export type FotoUploadRequest = Esquemas['FotoUploadRequest']

/** Medições do período, em ordem cronológica (padrão da API: último ano). */
export function listarMedidas(de?: string, ate?: string) {
  return dados<Medida[]>(api.GET('/api/v1/medidas', { params: { query: { de, ate } } }))
}

/** Registra a medição do dia. Se já houver uma na mesma data, a API atualiza essa. */
export function registrarMedida(corpo: MedidaRequest) {
  return dados<Medida>(api.POST('/api/v1/medidas', { body: corpo }))
}

export function atualizarMedida(id: string, corpo: MedidaRequest) {
  return dados<Medida>(api.PUT('/api/v1/medidas/{id}', { params: { path: { id } }, body: corpo }))
}

export function excluirMedida(id: string) {
  return semConteudo(api.DELETE('/api/v1/medidas/{id}', { params: { path: { id } } }))
}

export function listarFotos(de?: string, ate?: string) {
  return dados<Foto[]>(api.GET('/api/v1/medidas/fotos', { params: { query: { de, ate } } }))
}

export function excluirFoto(id: string) {
  return semConteudo(api.DELETE('/api/v1/medidas/fotos/{id}', { params: { path: { id } } }))
}

/**
 * Envia uma foto em 2 passos:
 *  1. pede à API uma URL temporária de envio (503 se o servidor não tiver storage configurado);
 *  2. envia o arquivo DIRETO para essa URL (storage, ex.: S3) — a foto não passa pela API.
 * Se o passo 2 falhar, apaga o registro criado no passo 1.
 */
export async function enviarFoto(arquivo: File, data: string, angulo: FotoUploadRequest['angulo']) {
  const contentType = arquivo.type
  const pedido = await dados<Esquemas['FotoUploadResponse']>(
    api.POST('/api/v1/medidas/fotos', { body: { data, angulo, contentType } }),
  )
  try {
    // fetch comum (sem o token da API): a URL já vem assinada pelo servidor.
    const resposta = await fetch(pedido.uploadUrl!, {
      method: pedido.metodo ?? 'PUT',
      headers: { 'Content-Type': pedido.contentType ?? contentType },
      body: arquivo,
    })
    if (!resposta.ok) throw new Error(`Falha ao enviar a foto (${resposta.status})`)
  } catch (erro) {
    await excluirFoto(pedido.fotoId!).catch(() => undefined)
    throw erro
  }
  return pedido.fotoId!
}
