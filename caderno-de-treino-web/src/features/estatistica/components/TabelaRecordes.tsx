import { Link } from 'react-router'
import { formatarData } from '@/shared/lib/datas'
import { formatarPeso, type UnidadePeso } from '@/shared/lib/peso'
import { TIPOS_RECORDE, opcoes, type TipoRecorde } from '@/shared/lib/rotulos'
import type { Recorde } from '../api'
import { agruparRecordes, ehPeso } from '../recordes'

function valor(r: Recorde | undefined, tipo: TipoRecorde, unidade: UnidadePeso) {
  if (!r || r.valor == null) return '—'
  return ehPeso(tipo) ? formatarPeso(r.valor, unidade) : `${r.valor} reps`
}

/** Recordes pessoais: uma linha por exercício, uma coluna por tipo de recorde. */
export function TabelaRecordes({ recordes, unidade }: { recordes: Recorde[]; unidade: UnidadePeso }) {
  const tipos = opcoes(TIPOS_RECORDE)
  return (
    <div className="overflow-x-auto rounded-xl border border-borda bg-superficie">
      <table className="w-full min-w-[560px] text-left text-sm">
        <thead className="text-xs text-suave">
          <tr>
            <th className="px-3 py-2 font-medium">Exercício</th>
            {tipos.map((t) => (
              <th key={t.valor} className="px-3 py-2 font-medium">
                {t.rotulo}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {agruparRecordes(recordes).map((item) => (
            <tr key={item.exercicioId} className="border-t border-borda">
              <td className="px-3 py-2">
                <Link to={`/exercicios/${item.exercicioId}`} className="font-medium hover:text-primaria hover:underline">
                  {item.exercicioNome}
                </Link>
              </td>
              {tipos.map((t) => {
                const r = item.porTipo[t.valor]
                return (
                  <td key={t.valor} className="px-3 py-2" title={r ? `em ${formatarData(r.alcancadoEm)}` : undefined}>
                    {valor(r, t.valor, unidade)}
                  </td>
                )
              })}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
