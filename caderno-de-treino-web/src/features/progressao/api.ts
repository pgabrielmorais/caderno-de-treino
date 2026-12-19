/** Chamada à API do "treino do dia" (qual divisão fazer hoje e as cargas sugeridas). */
import { api, dados, type Esquemas } from '@/shared/api'
import { fusoDoNavegador } from '@/shared/lib/datas'

export type TreinoDoDia = Esquemas['TreinoDoDiaResponse']
export type Sugestao = Esquemas['SugestaoCargaResponse']

/** Sem divisaoId, a API escolhe pela agenda do plano ou pelo rodízio A→B→C. */
export function buscarTreinoDoDia(divisaoId?: string) {
  return dados<TreinoDoDia>(
    api.GET('/api/v1/treino-do-dia', { params: { query: { fuso: fusoDoNavegador(), divisaoId } } }),
  )
}
