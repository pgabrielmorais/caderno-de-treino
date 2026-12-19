import { useState } from 'react'
import { mensagemDeErro } from '@/shared/api'
import { Botao } from '@/shared/components/ui/Botao'
import { CaixaDeMarcar, Entrada, Rotulo } from '@/shared/components/ui/Campos'
import type { Preferencias } from '../api'
import { useSalvarPreferencias } from '../hooks'

/** "Avise se eu ficar X dias sem treinar" (de 2 a 30 dias). */
export function AvisoInatividade({ preferencias }: { preferencias: Preferencias }) {
  const salvar = useSalvarPreferencias()
  const [avisar, setAvisar] = useState(preferencias.avisarInatividade ?? false)
  const [dias, setDias] = useState(String(preferencias.diasInatividade ?? 4))
  const diasNumero = Number(dias)
  const valido = Number.isInteger(diasNumero) && diasNumero >= 2 && diasNumero <= 30

  return (
    <div className="flex flex-col gap-2">
      <div className="flex flex-wrap items-center gap-2 text-sm">
        <CaixaDeMarcar id="inatividade-avisar" rotulo="Avisar se eu ficar" checked={avisar} onChange={(e) => setAvisar(e.target.checked)} />
        <Rotulo htmlFor="inatividade-dias" className="sr-only">
          Dias sem treinar
        </Rotulo>
        <Entrada id="inatividade-dias" inputMode="numeric" value={dias} onChange={(e) => setDias(e.target.value)} className="w-16" aria-invalid={!valido} />
        <span>dias sem treinar</span>
        <Botao
          tamanho="pequeno"
          variante="secundario"
          disabled={!valido}
          carregando={salvar.isPending}
          onClick={() => salvar.mutate({ avisarInatividade: avisar, diasInatividade: diasNumero })}
        >
          Salvar
        </Botao>
      </div>
      {!valido && <p className="text-xs text-perigo">Use um número de 2 a 30.</p>}
      {salvar.isSuccess && <p className="text-xs text-sucesso">Preferência salva.</p>}
      {salvar.isError && <p className="text-xs text-perigo">{mensagemDeErro(salvar.error)}</p>}
    </div>
  )
}
