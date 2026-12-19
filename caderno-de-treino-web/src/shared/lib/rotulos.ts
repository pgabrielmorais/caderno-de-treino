/**
 * Textos em português para os valores fixos (enums) da API.
 * A API manda "POSTERIOR_COXA"; a tela mostra "Posterior de coxa".
 * Os tipos vêm do Swagger: se a API ganhar um valor novo, o TypeScript avisa que falta o rótulo.
 */
import type { Esquemas } from '@/shared/api'

type Valores<T> = NonNullable<T>
type Dicionario<T extends string> = Record<T, string>

export type GrupoMuscular = Valores<Esquemas['GrupoMuscularRequest']['grupoMuscular']>
export type Equipamento = Valores<Esquemas['ExercicioRequest']['equipamento']>
export type TipoExercicio = Valores<Esquemas['ExercicioRequest']['tipo']>
export type Objetivo = Valores<Esquemas['PlanoRequest']['objetivo']>
export type Metodo = Valores<Esquemas['PrescricaoRequest']['metodo']>
export type DiaSemana = Valores<Esquemas['LembreteRequest']['diaSemana']>
export type TipoSerie = Valores<Esquemas['SerieRequest']['tipo']>
export type AnguloFoto = Valores<Esquemas['FotoUploadRequest']['angulo']>
export type TipoRecorde = Valores<Esquemas['RecordeResponse']['tipo']>
export type MotivoTreino = Valores<Esquemas['TreinoDoDiaResponse']['motivo']>
export type AcaoSugestao = Valores<Esquemas['SugestaoCargaResponse']['acao']>

export const GRUPOS_MUSCULARES: Dicionario<GrupoMuscular> = {
  PEITO: 'Peito',
  COSTAS: 'Costas',
  OMBRO: 'Ombro',
  TRAPEZIO: 'Trapézio',
  BICEPS: 'Bíceps',
  TRICEPS: 'Tríceps',
  ANTEBRACO: 'Antebraço',
  ABDOMEN: 'Abdômen',
  LOMBAR: 'Lombar',
  QUADRICEPS: 'Quadríceps',
  POSTERIOR_COXA: 'Posterior de coxa',
  GLUTEO: 'Glúteo',
  ADUTOR: 'Adutor',
  PANTURRILHA: 'Panturrilha',
}

export const EQUIPAMENTOS: Dicionario<Equipamento> = {
  BARRA: 'Barra',
  HALTER: 'Halter',
  MAQUINA: 'Máquina',
  CABO: 'Cabo / polia',
  SMITH: 'Smith',
  PESO_CORPORAL: 'Peso corporal',
  KETTLEBELL: 'Kettlebell',
  ELASTICO: 'Elástico',
  OUTRO: 'Outro',
}

export const TIPOS_EXERCICIO: Dicionario<TipoExercicio> = {
  COMPOSTO: 'Composto (várias articulações)',
  ISOLADO: 'Isolado (uma articulação)',
}

export const OBJETIVOS: Dicionario<Objetivo> = {
  HIPERTROFIA: 'Hipertrofia',
  FORCA: 'Força',
  RESISTENCIA: 'Resistência',
  EMAGRECIMENTO: 'Emagrecimento',
  CONDICIONAMENTO: 'Condicionamento',
}

export const METODOS: Dicionario<Metodo> = {
  NORMAL: 'Normal',
  DROP_SET: 'Drop-set',
  REST_PAUSE: 'Rest-pause',
  PIRAMIDE: 'Pirâmide',
  CLUSTER: 'Cluster',
  ATE_FALHA: 'Até a falha',
}

/** Na ordem do calendário brasileiro (domingo primeiro). */
export const DIAS_SEMANA: Dicionario<DiaSemana> = {
  SUNDAY: 'Domingo',
  MONDAY: 'Segunda',
  TUESDAY: 'Terça',
  WEDNESDAY: 'Quarta',
  THURSDAY: 'Quinta',
  FRIDAY: 'Sexta',
  SATURDAY: 'Sábado',
}

export const DIAS_SEMANA_CURTOS: Dicionario<DiaSemana> = {
  SUNDAY: 'Dom',
  MONDAY: 'Seg',
  TUESDAY: 'Ter',
  WEDNESDAY: 'Qua',
  THURSDAY: 'Qui',
  FRIDAY: 'Sex',
  SATURDAY: 'Sáb',
}

export const TIPOS_SERIE: Dicionario<TipoSerie> = {
  AQUECIMENTO: 'Aquecimento',
  TRABALHO: 'Trabalho',
  DROP: 'Drop',
  FALHA: 'Falha',
}

export const ANGULOS_FOTO: Dicionario<AnguloFoto> = {
  FRENTE: 'Frente',
  LADO: 'Lado',
  COSTAS: 'Costas',
  OUTRO: 'Outro',
}

export const TIPOS_RECORDE: Dicionario<TipoRecorde> = {
  CARGA_MAXIMA: 'Carga máxima',
  UM_RM_ESTIMADO: '1RM estimado',
  VOLUME_SERIE: 'Volume numa série',
  REPS_MAXIMAS: 'Mais repetições',
}

export const MOTIVOS_TREINO: Dicionario<MotivoTreino> = {
  AGENDADA_PARA_HOJE: 'Agendado para hoje no seu plano.',
  PROXIMA_DA_SEQUENCIA: 'Próximo da sequência (rodízio das divisões).',
  INICIO_DO_CICLO: 'Primeiro treino do ciclo.',
  DIA_DE_DESCANSO: 'Hoje é dia de descanso no seu plano.',
  ESCOLHIDA_PELO_USUARIO: 'Divisão escolhida por você.',
  SEM_PLANO_ATIVO: 'Você ainda não tem um plano ativo.',
}

export const ACOES_SUGESTAO: Dicionario<AcaoSugestao> = {
  AUMENTAR: 'Aumentar',
  MANTER: 'Manter',
  REDUZIR: 'Reduzir',
}

/** Transforma um dicionário em opções para <select>: [{ valor: 'PEITO', rotulo: 'Peito' }, ...] */
export function opcoes<T extends string>(dicionario: Dicionario<T>) {
  return (Object.entries(dicionario) as [T, string][]).map(([valor, rotulo]) => ({ valor, rotulo }))
}
