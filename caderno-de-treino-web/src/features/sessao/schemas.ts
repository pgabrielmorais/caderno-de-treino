/** Regras do formulário de série (mesmas do SerieRequest da API). */
import { TIPOS_SERIE } from '@/shared/lib/rotulos'
import { numeroObrigatorio, numeroOpcional, textoOpcional, z } from '@/shared/lib/validacao'

export const schemaSerie = z.object({
  reps: numeroObrigatorio(z.number().int('Inteiro').min(0).max(200)),
  carga: numeroObrigatorio(z.number().min(0, 'Mínimo 0')),
  rir: numeroOpcional(z.number().int('Inteiro').min(0).max(10)),
  tipo: z.enum(Object.keys(TIPOS_SERIE) as [keyof typeof TIPOS_SERIE]),
})

export type FormSerieEntrada = z.input<typeof schemaSerie>
export type FormSerie = z.output<typeof schemaSerie>

export const schemaFinalizar = z.object({
  rpeSessao: numeroOpcional(z.number().int().min(1).max(10)),
  observacao: textoOpcional(1000),
})
