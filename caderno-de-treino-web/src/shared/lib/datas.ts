/**
 * Datas: a API usa UTC (ex.: "2026-12-07T21:30:00Z") e datas sem hora ("2026-12-07").
 * Aqui convertemos para o horário local do navegador só na hora de exibir (docs/ARQUITETURA.md, seção 7).
 */
import { format, formatDistanceToNow, parseISO } from 'date-fns'
import { ptBR } from 'date-fns/locale'

/** Fuso do navegador, ex.: "America/Sao_Paulo". Enviado nas rotas que agrupam por dia/semana. */
export function fusoDoNavegador() {
  return Intl.DateTimeFormat().resolvedOptions().timeZone
}

/** Data de hoje no fuso local, no formato da API: "2026-12-07". */
export function hojeISO() {
  return format(new Date(), 'yyyy-MM-dd')
}

/** Date → "2026-12-07" (data local). */
export function dataISO(data: Date) {
  return format(data, 'yyyy-MM-dd')
}

/** "2026-12-07" ou "2026-12-07T21:30:00Z" → "07/12/2026" */
export function formatarData(valor: string | null | undefined) {
  return valor ? format(parseISO(valor), 'dd/MM/yyyy') : '—'
}

/** "2026-12-07T21:30:00Z" → "07/12/2026 18:30" (no horário local) */
export function formatarDataHora(valor: string | null | undefined) {
  return valor ? format(parseISO(valor), 'dd/MM/yyyy HH:mm') : '—'
}

/** "2026-12-07" → "seg., 07 de dez." */
export function formatarDataCurta(valor: string | null | undefined) {
  return valor ? format(parseISO(valor), "EEE, dd 'de' MMM", { locale: ptBR }) : '—'
}

/** "2026-12-07" → "07/12" (eixo de gráficos) */
export function formatarDiaMes(valor: string) {
  return format(parseISO(valor), 'dd/MM')
}

/** "2026-12-04T10:00:00Z" → "há 3 dias" */
export function formatarHaQuantoTempo(valor: string | null | undefined) {
  return valor ? formatDistanceToNow(parseISO(valor), { locale: ptBR, addSuffix: true }) : '—'
}

/** 75 → "1h15"; 40 → "40 min" */
export function formatarDuracao(minutos: number | null | undefined) {
  if (minutos === null || minutos === undefined) return '—'
  const horas = Math.floor(minutos / 60)
  const resto = minutos % 60
  if (horas === 0) return `${resto} min`
  return `${horas}h${String(resto).padStart(2, '0')}`
}

/** 90 → "1:30" (segundos de descanso) */
export function formatarSegundos(segundos: number | null | undefined) {
  if (segundos === null || segundos === undefined) return '—'
  const min = Math.floor(segundos / 60)
  return `${min}:${String(segundos % 60).padStart(2, '0')}`
}
