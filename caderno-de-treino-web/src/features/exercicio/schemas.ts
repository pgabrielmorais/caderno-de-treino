/** Regras do formulário de exercício personalizado (mesmas do ExercicioRequest da API). */
import { GRUPOS_MUSCULARES, EQUIPAMENTOS, TIPOS_EXERCICIO, type GrupoMuscular } from '@/shared/lib/rotulos'
import { textoOpcional, z } from '@/shared/lib/validacao'
import type { Exercicio, ExercicioRequest } from './api'

const grupo = z.enum(Object.keys(GRUPOS_MUSCULARES) as [GrupoMuscular, ...GrupoMuscular[]])

export const schemaExercicio = z
  .object({
    nome: z.string().trim().min(1, 'Informe o nome').max(120),
    equipamento: z.enum(Object.keys(EQUIPAMENTOS) as [keyof typeof EQUIPAMENTOS]),
    tipo: z.enum(Object.keys(TIPOS_EXERCICIO) as [keyof typeof TIPOS_EXERCICIO]),
    instrucoes: textoOpcional(2000),
    gruposPrincipais: z.array(grupo).min(1, 'Escolha pelo menos um grupo principal'),
    gruposSecundarios: z.array(grupo),
  })
  .refine((d) => d.gruposPrincipais.length + d.gruposSecundarios.length <= 6, {
    path: ['gruposSecundarios'],
    message: 'No máximo 6 grupos no total',
  })

export type FormExercicioEntrada = z.input<typeof schemaExercicio>
export type FormExercicio = z.output<typeof schemaExercicio>

/** Valores iniciais do formulário (vazio ou a partir de um exercício existente). */
export function valoresIniciaisExercicio(exercicio?: Exercicio): FormExercicioEntrada {
  return {
    nome: exercicio?.nome ?? '',
    equipamento: exercicio?.equipamento ?? 'BARRA',
    tipo: exercicio?.tipo ?? 'COMPOSTO',
    instrucoes: exercicio?.instrucoes ?? '',
    gruposPrincipais: exercicio?.gruposPrincipais ?? [],
    gruposSecundarios: (exercicio?.gruposSecundarios ?? []).filter((g) => !exercicio?.gruposPrincipais?.includes(g)),
  }
}

/** Formulário → corpo da API (a API recebe uma lista única de grupos com "principal"). */
export function paraExercicioRequest(form: FormExercicio, id: string, versao?: number): ExercicioRequest {
  return {
    id,
    versao,
    nome: form.nome,
    equipamento: form.equipamento,
    tipo: form.tipo,
    instrucoes: form.instrucoes,
    grupos: [
      ...form.gruposPrincipais.map((g) => ({ grupoMuscular: g, principal: true })),
      ...form.gruposSecundarios
        .filter((g) => !form.gruposPrincipais.includes(g))
        .map((g) => ({ grupoMuscular: g, principal: false })),
    ],
  }
}
