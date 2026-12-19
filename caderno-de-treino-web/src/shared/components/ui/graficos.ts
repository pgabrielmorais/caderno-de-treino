/**
 * Aparência comum dos gráficos (Recharts). As cores vêm do tema (index.css), então o modo
 * escuro funciona sozinho. Regras: marcas finas, grade discreta, um único eixo Y.
 */
export const CORES_GRAFICO = {
  serie1: 'var(--color-serie-1)',
  serie2: 'var(--color-serie-2)',
  grade: 'var(--color-borda)',
  texto: 'var(--color-suave)',
}

export const EIXO = { stroke: CORES_GRAFICO.texto, fontSize: 12, tickLine: false, axisLine: false } as const

export const ESTILO_TOOLTIP = {
  contentStyle: {
    background: 'var(--color-superficie)',
    border: '1px solid var(--color-borda)',
    borderRadius: 8,
    color: 'var(--color-texto)',
    fontSize: 12,
  },
  labelStyle: { color: 'var(--color-texto)', fontWeight: 600 },
  itemStyle: { color: 'var(--color-texto)' },
} as const
