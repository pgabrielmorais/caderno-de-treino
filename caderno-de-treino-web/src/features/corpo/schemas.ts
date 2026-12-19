/** Formulário de medidas: mesmos limites do MedidaRequest da API. Peso na unidade do usuário. */
import { kgParaUnidade, unidadeParaKg, type UnidadePeso } from '@/shared/lib/peso'
import { numeroOpcional, textoOpcional, z } from '@/shared/lib/validacao'
import type { Medida, MedidaRequest } from './api'

export const CAMPOS_CM = [
  ['cinturaCm', 'Cintura', 20, 300],
  ['quadrilCm', 'Quadril', 20, 300],
  ['peitoCm', 'Peito', 20, 300],
  ['bracoCm', 'Braço', 10, 100],
  ['coxaCm', 'Coxa', 20, 150],
  ['panturrilhaCm', 'Panturrilha', 10, 100],
] as const

type CampoCm = (typeof CAMPOS_CM)[number][0]

const cm = (min: number, max: number) => numeroOpcional(z.number().min(min).max(max))

export const schemaMedida = z
  .object({
    data: z.string().min(1, 'Informe a data'),
    peso: numeroOpcional(z.number().positive()),
    gorduraPct: numeroOpcional(z.number().min(2).max(70)),
    cinturaCm: cm(20, 300),
    quadrilCm: cm(20, 300),
    peitoCm: cm(20, 300),
    bracoCm: cm(10, 100),
    coxaCm: cm(20, 150),
    panturrilhaCm: cm(10, 100),
    observacao: textoOpcional(500),
  })
  .refine((m) => [m.peso, m.gorduraPct, ...CAMPOS_CM.map(([c]) => m[c])].some((v) => v !== undefined), {
    path: ['peso'],
    message: 'Preencha pelo menos uma medida',
  })

export type FormMedidaEntrada = z.input<typeof schemaMedida>
export type FormMedida = z.output<typeof schemaMedida>

export function valoresIniciaisMedida(medida: Medida | undefined, unidade: UnidadePeso, hoje: string): FormMedidaEntrada {
  const v = (n: number | undefined) => n ?? ''
  const cms = Object.fromEntries(CAMPOS_CM.map(([c]) => [c, v(medida?.[c])])) as Record<CampoCm, number | ''>
  return {
    data: medida?.data ?? hoje,
    peso: medida?.pesoKg == null ? '' : kgParaUnidade(medida.pesoKg, unidade),
    gorduraPct: v(medida?.gorduraPct),
    ...cms,
    observacao: medida?.observacao ?? '',
  }
}

export function paraMedidaRequest(form: FormMedida, id: string, unidade: UnidadePeso): MedidaRequest {
  const { peso, ...resto } = form
  return { ...resto, id, pesoKg: peso === undefined ? undefined : unidadeParaKg(peso, unidade) }
}
