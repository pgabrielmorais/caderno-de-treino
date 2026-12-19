import { Trash2 } from 'lucide-react'
import { useState } from 'react'
import { mensagemDeErro } from '@/shared/api'
import { Botao } from '@/shared/components/ui/Botao'
import { CaixaDeMarcar, Entrada, Rotulo, Selecao } from '@/shared/components/ui/Campos'
import { fusoDoNavegador } from '@/shared/lib/datas'
import { DIAS_SEMANA, opcoes, type DiaSemana } from '@/shared/lib/rotulos'
import type { Lembrete } from '../api'
import { useExcluirLembrete, useSalvarLembrete } from '../hooks'

/** Um lembrete (dia + horário + ligado/desligado). Sem lembrete = linha para criar um novo. */
export function LinhaLembrete({ lembrete }: { lembrete?: Lembrete }) {
  const salvar = useSalvarLembrete()
  const excluir = useExcluirLembrete()
  const [dia, setDia] = useState<DiaSemana>(lembrete?.diaSemana ?? 'MONDAY')
  // A API pode mandar "18:30:00"; o campo de horário usa "18:30".
  const [horario, setHorario] = useState(lembrete?.horario?.slice(0, 5) ?? '18:00')
  const [ativo, setAtivo] = useState(lembrete?.ativo ?? true)
  const id = lembrete?.id ?? 'novo'
  const alterado = !lembrete || dia !== lembrete.diaSemana || horario !== lembrete.horario?.slice(0, 5) || ativo !== lembrete.ativo

  function enviar() {
    salvar.mutate(
      { id: lembrete?.id, corpo: { diaSemana: dia, horario, ativo, fusoHorario: fusoDoNavegador() } },
      { onSuccess: () => !lembrete && setHorario('18:00') },
    )
  }

  return (
    <li className="flex flex-col gap-1">
      <div className="flex flex-wrap items-center gap-2">
        <Rotulo htmlFor={`lembrete-dia-${id}`} className="sr-only">
          Dia da semana
        </Rotulo>
        <Selecao id={`lembrete-dia-${id}`} value={dia} onChange={(e) => setDia(e.target.value as DiaSemana)} className="w-36">
          {opcoes(DIAS_SEMANA).map((o) => (
            <option key={o.valor} value={o.valor}>
              {o.rotulo}
            </option>
          ))}
        </Selecao>
        <Rotulo htmlFor={`lembrete-hora-${id}`} className="sr-only">
          Horário
        </Rotulo>
        <Entrada id={`lembrete-hora-${id}`} type="time" value={horario} onChange={(e) => setHorario(e.target.value)} className="w-32" />
        {lembrete && <CaixaDeMarcar id={`lembrete-ativo-${id}`} rotulo="Ligado" checked={ativo} onChange={(e) => setAtivo(e.target.checked)} />}
        {alterado && (
          <Botao tamanho="pequeno" variante={lembrete ? 'secundario' : 'primario'} carregando={salvar.isPending} onClick={enviar}>
            {lembrete ? 'Salvar' : 'Adicionar'}
          </Botao>
        )}
        {lembrete && (
          <Botao
            variante="fantasma"
            tamanho="icone"
            aria-label="Excluir lembrete"
            carregando={excluir.isPending}
            onClick={() => excluir.mutate(lembrete.id!)}
          >
            <Trash2 className="h-4 w-4 text-perigo" />
          </Botao>
        )}
      </div>
      {(salvar.isError || excluir.isError) && (
        <p className="text-xs text-perigo" role="alert">
          {mensagemDeErro(salvar.error ?? excluir.error)}
        </p>
      )}
    </li>
  )
}
