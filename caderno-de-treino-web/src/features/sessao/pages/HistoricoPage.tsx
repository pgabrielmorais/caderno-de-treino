import { ChevronRight } from 'lucide-react'
import { useState } from 'react'
import { Link } from 'react-router'
import { useUnidadePeso } from '@/features/usuario'
import { Pagina } from '@/shared/components/layout/Pagina'
import { Campo, Entrada } from '@/shared/components/ui/Campos'
import { Carregando, ErroAoCarregar, EstadoVazio } from '@/shared/components/ui/Estados'
import { Paginacao } from '@/shared/components/ui/Paginacao'
import { Selo } from '@/shared/components/ui/Selo'
import { formatarDataHora, formatarDuracao } from '@/shared/lib/datas'
import { formatarPeso } from '@/shared/lib/peso'
import type { FiltrosHistorico } from '../api'
import { useSessoes } from '../hooks'

/** /historico — treinos finalizados, com filtro por período. */
export function HistoricoPage() {
  const unidade = useUnidadePeso()
  const [filtros, setFiltros] = useState<FiltrosHistorico>({ pagina: 0 })
  const consulta = useSessoes(filtros)

  return (
    <Pagina titulo="Histórico" descricao="Seus treinos finalizados, do mais recente ao mais antigo.">
      <div className="grid grid-cols-2 gap-3 sm:max-w-md">
        <Campo id="hist-de" rotulo="De">
          <Entrada id="hist-de" type="date" value={filtros.de ?? ''} onChange={(e) => setFiltros({ ...filtros, de: e.target.value, pagina: 0 })} />
        </Campo>
        <Campo id="hist-ate" rotulo="Até">
          <Entrada id="hist-ate" type="date" value={filtros.ate ?? ''} onChange={(e) => setFiltros({ ...filtros, ate: e.target.value, pagina: 0 })} />
        </Campo>
      </div>
      {consulta.isPending ? (
        <Carregando />
      ) : consulta.isError ? (
        <ErroAoCarregar erro={consulta.error} aoTentarDeNovo={() => consulta.refetch()} />
      ) : !consulta.data.conteudo?.length ? (
        <EstadoVazio titulo="Nenhum treino finalizado neste período." />
      ) : (
        <>
          <ul className="divide-y divide-borda overflow-hidden rounded-xl border border-borda bg-superficie">
            {consulta.data.conteudo.map((s) => (
              <li key={s.id}>
                <Link to={`/historico/${s.id}`} className="flex items-center gap-3 px-4 py-3 hover:bg-destaque">
                  <div className="min-w-0 flex-1">
                    <p className="flex flex-wrap items-center gap-2 font-medium">
                      {s.nome}
                      {s.deload && <Selo cor="alerta">Deload</Selo>}
                    </p>
                    <p className="text-xs text-suave">
                      {formatarDataHora(s.inicio)} · {formatarDuracao(s.duracaoMin)} · {s.totalExercicios ?? 0} exercícios ·{' '}
                      {s.totalSeries ?? 0} séries · {formatarPeso(s.volumeTotalKg ?? 0, unidade)}
                      {s.rpeSessao ? ` · esforço ${s.rpeSessao}/10` : ''}
                    </p>
                  </div>
                  <ChevronRight className="h-4 w-4 text-suave" aria-hidden />
                </Link>
              </li>
            ))}
          </ul>
          <Paginacao
            pagina={consulta.data.pagina ?? 0}
            totalPaginas={consulta.data.totalPaginas ?? 0}
            aoMudar={(pagina) => setFiltros({ ...filtros, pagina })}
          />
        </>
      )}
    </Pagina>
  )
}
