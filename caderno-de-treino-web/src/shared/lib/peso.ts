/**
 * Pesos: a API guarda e devolve SEMPRE em kg. Se o usuário prefere libras (unidadePeso = LB),
 * o web converte só na tela: para mostrar (kg → lb) e ao enviar o que foi digitado (lb → kg).
 */
export type UnidadePeso = 'KG' | 'LB'

const LB_POR_KG = 2.20462262

function arredondar(valor: number, casas: number) {
  const fator = 10 ** casas
  return Math.round(valor * fator) / fator
}

/** 100 kg → 220,5 lb (com 1 casa decimal) */
export function kgParaUnidade(kg: number, unidade: UnidadePeso): number {
  return unidade === 'LB' ? arredondar(kg * LB_POR_KG, 1) : arredondar(kg, 2)
}

/** 220,5 lb → 100,02 kg (com 2 casas: é o que a API guarda) */
export function unidadeParaKg(valor: number, unidade: UnidadePeso): number {
  return unidade === 'LB' ? arredondar(valor / LB_POR_KG, 2) : arredondar(valor, 2)
}

export function siglaUnidade(unidade: UnidadePeso) {
  return unidade === 'LB' ? 'lb' : 'kg'
}

/** formatarPeso(82.5) → "82,5 kg"; formatarPeso(100, 'LB') → "220,5 lb"; vazio → "—" */
export function formatarPeso(kg: number | null | undefined, unidade: UnidadePeso = 'KG'): string {
  if (kg === null || kg === undefined) return '—'
  const valor = kgParaUnidade(kg, unidade)
  return `${valor.toLocaleString('pt-BR', { maximumFractionDigits: 2 })} ${siglaUnidade(unidade)}`
}
