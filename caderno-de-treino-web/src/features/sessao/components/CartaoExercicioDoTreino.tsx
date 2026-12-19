import { TrendingDown, TrendingUp, Minus } from 'lucide-react'
import { useState } from 'react'
import { UltimaExecucao } from '@/features/exercicio'
import { Cartao } from '@/shared/components/ui/Cartao'
import { Dialogo } from '@/shared/components/ui/Dialogo'
import { formatarSegundos } from '@/shared/lib/datas'
import { formatarPeso, kgParaUnidade, unidadeParaKg, type UnidadePeso } from '@/shared/lib/peso'
import { ACOES_SUGESTAO } from '@/shared/lib/rotulos'
import type { Serie } from '../api'
import type { ExercicioDoTreino } from '../exerciciosDoTreino'
import { useCorrigirSerie, useRegistrarSerie, useRemoverSerie } from '../hooks'
import type { FormSerie, FormSerieEntrada } from '../schemas'
import { FormularioSerie } from './FormularioSerie'
import { ListaSeries } from './ListaSeries'

type CartaoExercicioDoTreinoProps = { sessaoId: string; item: ExercicioDoTreino; unidade: UnidadePeso }

const ICONES_ACAO = { AUMENTAR: TrendingUp, MANTER: Minus, REDUZIR: TrendingDown }

/** Valores para a próxima série: repete a última feita; senão usa a sugestão; senão o plano. */
function proximaSerie(item: ExercicioDoTreino, unidade: UnidadePeso): FormSerieEntrada {
  const ultima = item.series.at(-1)
  const cargaKg = ultima?.cargaKg ?? item.sugestao?.cargaKg ?? item.prescricao?.cargaKg
  return {
    reps: ultima?.reps ?? item.sugestao?.repsAlvo ?? item.prescricao?.repsMin ?? '',
    carga: cargaKg === undefined || cargaKg === null ? '' : kgParaUnidade(cargaKg, unidade),
    rir: ultima?.rir ?? item.prescricao?.rirAlvo ?? '',
    tipo: 'TRABALHO',
  }
}

/** Um exercício do treino em andamento: alvo, sugestão, última vez, séries feitas e nova série. */
export function CartaoExercicioDoTreino({ sessaoId, item, unidade }: CartaoExercicioDoTreinoProps) {
  const registrar = useRegistrarSerie()
  const corrigir = useCorrigirSerie()
  const remover = useRemoverSerie()
  const [editando, setEditando] = useState<Serie | null>(null)
  const { prescricao: p, sugestao } = item
  const IconeAcao = sugestao?.acao ? ICONES_ACAO[sugestao.acao] : null

  function registrarNova(form: FormSerie) {
    registrar.mutate({
      sessaoId,
      corpo: {
        id: crypto.randomUUID(), // id gerado aqui: reenviar não duplica a série
        exercicioId: item.exercicioId,
        exercicioPrescritoId: p?.id,
        reps: form.reps,
        cargaKg: unidadeParaKg(form.carga, unidade),
        rir: form.rir,
        tipo: form.tipo,
        concluidaEm: new Date().toISOString(),
      },
    })
  }

  return (
    <Cartao className="flex flex-col gap-3">
      <div>
        <h2 className="font-semibold">{item.nome}</h2>
        {p && (
          <p className="text-sm text-suave">
            Alvo: {p.series} × {p.repsMin}–{p.repsMax} reps
            {p.cargaKg != null && ` · ${formatarPeso(p.cargaKg, unidade)}`}
            {p.rirAlvo != null && ` · RIR ${p.rirAlvo}`} · descanso {formatarSegundos(p.descansoSeg)}
            {p.observacao && ` · ${p.observacao}`}
          </p>
        )}
        {sugestao?.cargaKg != null && (
          <p className="mt-1 flex items-center gap-1 text-sm text-primaria">
            {IconeAcao && <IconeAcao className="h-4 w-4" aria-hidden />}
            Sugestão: {sugestao.repsAlvo} reps × {formatarPeso(sugestao.cargaKg, unidade)}
            {sugestao.acao && ` (${ACOES_SUGESTAO[sugestao.acao].toLowerCase()})`}
          </p>
        )}
        <UltimaExecucao exercicioId={item.exercicioId} compacto />
      </div>

      <ListaSeries
        series={item.series}
        unidade={unidade}
        aoEditar={setEditando}
        aoRemover={(serie) => remover.mutate({ sessaoId, serieId: serie.id! })}
      />
      {p && (
        <p className="text-xs text-suave">
          {item.series.filter((s) => s.tipo !== 'AQUECIMENTO').length} de {p.series} séries de trabalho
        </p>
      )}

      {/* key muda a cada série: o formulário recomeça já com os valores da última. */}
      <FormularioSerie
        key={item.series.length}
        prefixo={`serie-${item.chave}`}
        valoresIniciais={proximaSerie(item, unidade)}
        unidade={unidade}
        textoBotao="Registrar série"
        carregando={registrar.isPending}
        erro={registrar.error ?? remover.error}
        aoEnviar={registrarNova}
      />

      <Dialogo aberto={!!editando} aoFechar={() => setEditando(null)} titulo={`Corrigir série — ${item.nome}`}>
        {editando && (
          <FormularioSerie
            prefixo={`corrigir-${editando.id}`}
            valoresIniciais={{
              reps: editando.reps ?? '',
              carga: kgParaUnidade(editando.cargaKg ?? 0, unidade),
              rir: editando.rir ?? '',
              tipo: editando.tipo ?? 'TRABALHO',
            }}
            unidade={unidade}
            textoBotao="Salvar"
            carregando={corrigir.isPending}
            erro={corrigir.error}
            aoEnviar={(form) =>
              corrigir.mutate(
                {
                  sessaoId,
                  serieId: editando.id!,
                  corpo: { reps: form.reps, cargaKg: unidadeParaKg(form.carga, unidade), rir: form.rir, tipo: form.tipo },
                },
                { onSuccess: () => setEditando(null) },
              )
            }
          />
        )}
      </Dialogo>
    </Cartao>
  )
}
