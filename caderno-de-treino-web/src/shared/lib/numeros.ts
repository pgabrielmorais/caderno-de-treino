/** 12345.6 → "12.345,6" */
export function formatarNumero(valor: number | null | undefined, casas = 1) {
  if (valor === null || valor === undefined) return '—'
  return valor.toLocaleString('pt-BR', { maximumFractionDigits: casas })
}

/**
 * Converte o texto de um <input type="number"> em número. Campo vazio vira undefined
 * (e não 0), para que campos opcionais não sejam enviados à API.
 */
export function numeroOuVazio(valor: unknown): number | undefined {
  if (valor === '' || valor === null || valor === undefined) return undefined
  const numero = typeof valor === 'number' ? valor : Number(String(valor).replace(',', '.'))
  return Number.isNaN(numero) ? undefined : numero
}
