/**
 * Configuração do Zod (validação dos formulários) e ajudantes para campos numéricos.
 *
 * Campos <input> sempre entregam TEXTO ("12,5" ou ""). Os ajudantes abaixo convertem para número
 * antes de validar; campo vazio vira undefined (opcional) ou erro "Obrigatório".
 */
import { z } from 'zod'
import { numeroOuVazio } from './numeros'

// Mensagens padrão do Zod em português do Brasil ("Obrigatório", "Formato inválido"...).
z.config(z.locales.ptBR())

export { z }

/** Número opcional. Ex.: numeroOpcional(z.number().min(0)) */
export function numeroOpcional(schema: z.ZodNumber = z.number()) {
  return z.preprocess(numeroOuVazio, schema.optional())
}

/** Número obrigatório. Ex.: numeroObrigatorio(z.number().int().min(1).max(20)) */
export function numeroObrigatorio(schema: z.ZodNumber = z.number()) {
  return z.preprocess(numeroOuVazio, schema.optional()).refine((valor) => valor !== undefined, 'Obrigatório') as z.ZodType<
    number,
    unknown
  >
}

/** Texto opcional: "" vira undefined (para não mandar string vazia à API). */
export function textoOpcional(max: number) {
  return z.preprocess((v) => (typeof v === 'string' && v.trim() === '' ? undefined : v), z.string().max(max).optional())
}
