import type { ReactNode } from 'react'

type TabelaDoGraficoProps = {
  colunas: string[]
  linhas: ReactNode[][]
}

/**
 * Os mesmos números do gráfico, em tabela (fechada por padrão). Ajuda quem usa leitor de tela,
 * quem tem dificuldade de distinguir cores e quem quer o valor exato.
 */
export function TabelaDoGrafico({ colunas, linhas }: TabelaDoGraficoProps) {
  return (
    <details className="text-sm">
      <summary className="cursor-pointer text-suave hover:text-texto">Ver em tabela</summary>
      <div className="mt-2 max-h-64 overflow-auto">
        <table className="w-full text-left">
          <thead className="text-xs text-suave">
            <tr>
              {colunas.map((c) => (
                <th key={c} className="px-2 py-1 font-medium">
                  {c}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {linhas.map((linha, i) => (
              <tr key={i} className="border-t border-borda">
                {linha.map((celula, j) => (
                  <td key={j} className="px-2 py-1">
                    {celula}
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </details>
  )
}
