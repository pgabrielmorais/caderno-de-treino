import { Trash2 } from 'lucide-react'
import { useState } from 'react'
import { Botao } from '@/shared/components/ui/Botao'
import { Rotulo, Selecao } from '@/shared/components/ui/Campos'
import { formatarData } from '@/shared/lib/datas'
import { ANGULOS_FOTO, opcoes, type AnguloFoto } from '@/shared/lib/rotulos'
import { cn } from '@/shared/lib/utils'
import type { Foto } from '../api'

type GaleriaFotosProps = { fotos: Foto[]; aoExcluir: (foto: Foto) => void }

/** Fotos por data e ângulo. Marque duas para comparar lado a lado. */
export function GaleriaFotos({ fotos, aoExcluir }: GaleriaFotosProps) {
  const [angulo, setAngulo] = useState<AnguloFoto | ''>('')
  const [comparando, setComparando] = useState<string[]>([])
  const visiveis = fotos.filter((f) => !angulo || f.angulo === angulo).sort((a, b) => (b.data ?? '').localeCompare(a.data ?? ''))
  const escolhidas = comparando.map((id) => fotos.find((f) => f.id === id)).filter((f): f is Foto => !!f)

  function alternar(id: string) {
    // No máximo duas: escolher a terceira tira a mais antiga da comparação.
    setComparando((atual) => (atual.includes(id) ? atual.filter((x) => x !== id) : [...atual, id].slice(-2)))
  }

  return (
    <div className="flex flex-col gap-4">
      <div className="flex items-center gap-2">
        <Rotulo htmlFor="galeria-angulo">Ângulo</Rotulo>
        <Selecao id="galeria-angulo" value={angulo} onChange={(e) => setAngulo(e.target.value as AnguloFoto | '')} className="w-40">
          <option value="">Todos</option>
          {opcoes(ANGULOS_FOTO).map((o) => (
            <option key={o.valor} value={o.valor}>
              {o.rotulo}
            </option>
          ))}
        </Selecao>
      </div>

      {escolhidas.length === 2 && (
        <section aria-label="Comparação" className="grid grid-cols-2 gap-2">
          {escolhidas
            .sort((a, b) => (a.data ?? '').localeCompare(b.data ?? ''))
            .map((f) => (
              <figure key={f.id} className="flex flex-col gap-1">
                <img src={f.url} alt={`Foto de ${formatarData(f.data)}`} className="aspect-[3/4] w-full rounded-lg object-cover" />
                <figcaption className="text-center text-sm">{formatarData(f.data)}</figcaption>
              </figure>
            ))}
        </section>
      )}

      <ul className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-4">
        {visiveis.map((f) => (
          <li key={f.id} className={cn('flex flex-col gap-1 rounded-lg border p-1', comparando.includes(f.id!) ? 'border-primaria' : 'border-borda')}>
            <img
              src={f.url}
              alt={`${f.angulo ? ANGULOS_FOTO[f.angulo] : 'Foto'} em ${formatarData(f.data)}`}
              loading="lazy"
              className="aspect-[3/4] w-full rounded object-cover"
            />
            <div className="flex items-center justify-between gap-1 px-1 text-xs">
              <label className="flex cursor-pointer items-center gap-1">
                <input type="checkbox" className="accent-primaria" checked={comparando.includes(f.id!)} onChange={() => alternar(f.id!)} />
                {formatarData(f.data)}
              </label>
              <Botao variante="fantasma" tamanho="icone" aria-label={`Excluir foto de ${formatarData(f.data)}`} onClick={() => aoExcluir(f)}>
                <Trash2 className="h-4 w-4 text-perigo" />
              </Botao>
            </div>
          </li>
        ))}
      </ul>
      {fotos.length > 1 && escolhidas.length < 2 && <p className="text-xs text-suave">Marque duas fotos para comparar lado a lado.</p>}
    </div>
  )
}
