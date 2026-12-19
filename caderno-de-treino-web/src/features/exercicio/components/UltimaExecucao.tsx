import { Link } from 'react-router'
import { useUnidadePeso } from '@/features/usuario'
import { formatarData } from '@/shared/lib/datas'
import { formatarPeso } from '@/shared/lib/peso'
import { useUltimaExecucao } from '../hooks'

type UltimaExecucaoProps = { exercicioId: string; compacto?: boolean }

/** "Última vez": as séries do último treino com este exercício, para comparar. */
export function UltimaExecucao({ exercicioId, compacto }: UltimaExecucaoProps) {
  const unidade = useUnidadePeso()
  const { data, isPending } = useUltimaExecucao(exercicioId)
  if (isPending) return <p className="text-xs text-suave">Buscando a última vez...</p>
  if (!data) return <p className="text-xs text-suave">Primeira vez com este exercício.</p>

  const series = (data.series ?? []).map((s) => `${s.reps}×${formatarPeso(s.cargaKg, unidade)}`).join(' · ')
  if (compacto) {
    return (
      <p className="text-xs text-suave">
        Última vez ({formatarData(data.data)}): {series}
      </p>
    )
  }
  return (
    <div className="text-sm">
      <p>
        <Link to={`/historico/${data.sessaoId}`} className="text-primaria hover:underline">
          {data.sessaoNome ?? 'Treino'}
        </Link>{' '}
        em {formatarData(data.data)}
      </p>
      <p className="text-suave">{series}</p>
    </div>
  )
}
