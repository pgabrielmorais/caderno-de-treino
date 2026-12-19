import { Pencil, Trash2 } from 'lucide-react'
import { Botao } from '@/shared/components/ui/Botao'
import { formatarData } from '@/shared/lib/datas'
import { formatarNumero } from '@/shared/lib/numeros'
import { formatarPeso, type UnidadePeso } from '@/shared/lib/peso'
import type { Medida } from '../api'
import { CAMPOS_CM } from '../schemas'

type TabelaMedidasProps = {
  medidas: Medida[]
  unidade: UnidadePeso
  aoEditar: (medida: Medida) => void
  aoExcluir: (medida: Medida) => void
}

/** Todas as medições, mais recentes primeiro. Rola para o lado no celular. */
export function TabelaMedidas({ medidas, unidade, aoEditar, aoExcluir }: TabelaMedidasProps) {
  return (
    <div className="overflow-x-auto rounded-xl border border-borda bg-superficie">
      <table className="w-full min-w-[720px] text-left text-sm">
        <thead className="text-xs text-suave">
          <tr>
            <th className="px-3 py-2 font-medium">Data</th>
            <th className="px-3 py-2 font-medium">Peso</th>
            <th className="px-3 py-2 font-medium">Gordura</th>
            {CAMPOS_CM.map(([c, rotulo]) => (
              <th key={c} className="px-3 py-2 font-medium">
                {rotulo}
              </th>
            ))}
            <th className="px-3 py-2">
              <span className="sr-only">Ações</span>
            </th>
          </tr>
        </thead>
        <tbody>
          {[...medidas].reverse().map((m) => (
            <tr key={m.id} className="border-t border-borda">
              <td className="px-3 py-2" title={m.observacao}>
                {formatarData(m.data)}
              </td>
              <td className="px-3 py-2">{formatarPeso(m.pesoKg, unidade)}</td>
              <td className="px-3 py-2">{m.gorduraPct == null ? '—' : `${formatarNumero(m.gorduraPct)}%`}</td>
              {CAMPOS_CM.map(([c]) => (
                <td key={c} className="px-3 py-2">
                  {m[c] == null ? '—' : formatarNumero(m[c])}
                </td>
              ))}
              <td className="px-3 py-2 whitespace-nowrap">
                <Botao variante="fantasma" tamanho="icone" aria-label={`Corrigir medição de ${formatarData(m.data)}`} onClick={() => aoEditar(m)}>
                  <Pencil className="h-4 w-4" />
                </Botao>
                <Botao variante="fantasma" tamanho="icone" aria-label={`Excluir medição de ${formatarData(m.data)}`} onClick={() => aoExcluir(m)}>
                  <Trash2 className="h-4 w-4 text-perigo" />
                </Botao>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
