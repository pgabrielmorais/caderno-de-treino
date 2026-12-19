import { useTreinoDoDia } from '@/features/progressao'
import { TreinoPage, useSessaoEmAndamento } from '@/features/sessao'

/**
 * /treino — junta duas features: o treino em andamento (sessao) e as cargas sugeridas da
 * divisão (progressao). Fica no app/ porque uma feature não importa a outra nos dois sentidos:
 * progressao já usa sessao (para começar o treino), então sessao não pode usar progressao.
 */
export function TreinoComSugestoes() {
  const sessao = useSessaoEmAndamento()
  const divisaoId = sessao.data?.divisaoId
  const treino = useTreinoDoDia(divisaoId, !!divisaoId)
  return <TreinoPage divisao={treino.data?.divisao} sugestoes={treino.data?.sugestoes} />
}
