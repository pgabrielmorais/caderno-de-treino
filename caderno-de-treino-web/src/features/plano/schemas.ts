/**
 * Formulário do plano: regras de validação (as mesmas do PlanoRequest da API) e conversões
 * formulário ↔ API. Cargas aparecem na unidade do usuário (kg ou lb) e vão para a API em kg.
 */
import { kgParaUnidade, unidadeParaKg, type UnidadePeso } from '@/shared/lib/peso'
import { DIAS_SEMANA, METODOS, OBJETIVOS, type DiaSemana } from '@/shared/lib/rotulos'
import { numeroObrigatorio, numeroOpcional, textoOpcional, z } from '@/shared/lib/validacao'
import type { Plano, PlanoRequest } from './api'

const inteiro = (min: number, max: number) => z.number().int('Use um número inteiro').min(min).max(max)

const schemaPrescricao = z
  .object({
    id: z.string().optional(),
    exercicioId: z.string(),
    /** Só para mostrar na tela; não vai para a API. */
    exercicioNome: z.string(),
    series: numeroObrigatorio(inteiro(1, 20)),
    repsMin: numeroObrigatorio(inteiro(1, 100)),
    repsMax: numeroObrigatorio(inteiro(1, 100)),
    carga: numeroOpcional(z.number().min(0)),
    descansoSeg: numeroObrigatorio(inteiro(0, 900)),
    rirAlvo: numeroOpcional(inteiro(0, 10)),
    metodo: z.enum(Object.keys(METODOS) as [keyof typeof METODOS]),
    incremento: numeroOpcional(z.number().min(0.25, 'Mínimo 0,25')),
    grupoConjugado: numeroOpcional(inteiro(1, 20)),
    observacao: textoOpcional(500),
  })
  .refine((p) => p.repsMax >= p.repsMin, { path: ['repsMax'], message: 'Deve ser ≥ reps mínimas' })

const schemaDivisao = z.object({
  id: z.string().optional(),
  nome: z.string().trim().min(1, 'Dê um nome (ex.: Treino A)').max(60),
  diasSemana: z.array(z.enum(Object.keys(DIAS_SEMANA) as [DiaSemana])),
  exercicios: z.array(schemaPrescricao).min(1, 'Adicione pelo menos um exercício').max(20, 'Máximo de 20 exercícios'),
})

export const schemaPlano = z
  .object({
    nome: z.string().trim().min(1, 'Dê um nome ao plano').max(100),
    objetivo: z.enum(Object.keys(OBJETIVOS) as [keyof typeof OBJETIVOS]),
    descricao: textoOpcional(1000),
    dataInicio: z.string().optional(),
    dataFim: z.string().optional(),
    semanasAteDeload: numeroOpcional(inteiro(2, 16)),
    divisoes: z.array(schemaDivisao).min(1, 'Crie pelo menos uma divisão').max(7, 'Máximo de 7 divisões'),
  })
  .refine((p) => !p.dataInicio || !p.dataFim || p.dataFim >= p.dataInicio, {
    path: ['dataFim'],
    message: 'O fim deve ser depois do início',
  })

export type FormPlanoEntrada = z.input<typeof schemaPlano>
export type FormPlano = z.output<typeof schemaPlano>
export type FormPrescricaoEntrada = z.input<typeof schemaPrescricao>

const LETRAS = 'ABCDEFG'

export function novaDivisao(indice: number): FormPlanoEntrada['divisoes'][number] {
  return { nome: `Treino ${LETRAS[indice] ?? indice + 1}`, diasSemana: [], exercicios: [] }
}

export function novaPrescricao(exercicio: { id?: string; nome?: string }, descansoPadraoSeg = 90): FormPrescricaoEntrada {
  return {
    exercicioId: exercicio.id ?? '',
    exercicioNome: exercicio.nome ?? '',
    series: 3,
    repsMin: 8,
    repsMax: 12,
    carga: '',
    descansoSeg: descansoPadraoSeg,
    rirAlvo: '',
    metodo: 'NORMAL',
    incremento: '',
    grupoConjugado: '',
    observacao: '',
  }
}

/** Plano da API (ou nada, para um plano novo) → valores do formulário. */
export function valoresIniciaisPlano(plano: Plano | undefined, unidade: UnidadePeso): FormPlanoEntrada {
  if (!plano) {
    return { nome: '', objetivo: 'HIPERTROFIA', descricao: '', dataInicio: '', dataFim: '', semanasAteDeload: '', divisoes: [novaDivisao(0)] }
  }
  const vazioSeNulo = (v: number | undefined) => (v === undefined || v === null ? '' : v)
  return {
    nome: plano.nome ?? '',
    objetivo: plano.objetivo ?? 'HIPERTROFIA',
    descricao: plano.descricao ?? '',
    dataInicio: plano.dataInicio ?? '',
    dataFim: plano.dataFim ?? '',
    semanasAteDeload: vazioSeNulo(plano.semanasAteDeload),
    divisoes: (plano.divisoes ?? []).map((d) => ({
      id: d.id,
      nome: d.nome ?? '',
      diasSemana: d.diasSemana ?? [],
      exercicios: (d.exercicios ?? []).map((p) => ({
        id: p.id,
        exercicioId: p.exercicioId ?? '',
        exercicioNome: p.exercicioNome ?? '',
        series: p.series ?? 3,
        repsMin: p.repsMin ?? 8,
        repsMax: p.repsMax ?? 12,
        carga: p.cargaKg === undefined || p.cargaKg === null ? '' : kgParaUnidade(p.cargaKg, unidade),
        descansoSeg: p.descansoSeg ?? 90,
        rirAlvo: vazioSeNulo(p.rirAlvo),
        metodo: p.metodo ?? 'NORMAL',
        incremento: p.incrementoKg === undefined || p.incrementoKg === null ? '' : kgParaUnidade(p.incrementoKg, unidade),
        grupoConjugado: vazioSeNulo(p.grupoConjugado),
        observacao: p.observacao ?? '',
      })),
    })),
  }
}

/** Formulário validado → corpo do POST/PUT /planos. A ordem das listas é a ordem salva. */
export function paraPlanoRequest(form: FormPlano, id: string, unidade: UnidadePeso, versao?: number): PlanoRequest {
  const kg = (v: number | undefined) => (v === undefined ? undefined : unidadeParaKg(v, unidade))
  return {
    id,
    versao,
    nome: form.nome,
    objetivo: form.objetivo,
    descricao: form.descricao,
    dataInicio: form.dataInicio || undefined,
    dataFim: form.dataFim || undefined,
    semanasAteDeload: form.semanasAteDeload,
    divisoes: form.divisoes.map((d) => ({
      id: d.id,
      nome: d.nome,
      diasSemana: d.diasSemana,
      exercicios: d.exercicios.map((p) => ({
        id: p.id,
        exercicioId: p.exercicioId,
        series: p.series,
        repsMin: p.repsMin,
        repsMax: p.repsMax,
        cargaKg: kg(p.carga),
        descansoSeg: p.descansoSeg,
        rirAlvo: p.rirAlvo,
        metodo: p.metodo,
        incrementoKg: kg(p.incremento),
        grupoConjugado: p.grupoConjugado,
        observacao: p.observacao,
      })),
    })),
  }
}
