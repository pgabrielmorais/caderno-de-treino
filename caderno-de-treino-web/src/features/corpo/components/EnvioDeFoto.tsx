import { useRef, useState } from 'react'
import { ehErroDaApi, mensagemDeErro } from '@/shared/api'
import { Aviso } from '@/shared/components/ui/Aviso'
import { Botao } from '@/shared/components/ui/Botao'
import { Campo, Entrada, Selecao } from '@/shared/components/ui/Campos'
import { hojeISO } from '@/shared/lib/datas'
import { ANGULOS_FOTO, opcoes, type AnguloFoto } from '@/shared/lib/rotulos'
import { useEnviarFoto } from '../hooks'

const TIPOS_ACEITOS = ['image/jpeg', 'image/png', 'image/webp']

/** Escolher a foto, a data e o ângulo, e enviar. */
export function EnvioDeFoto() {
  const enviar = useEnviarFoto()
  const campoArquivo = useRef<HTMLInputElement>(null)
  const [arquivo, setArquivo] = useState<File | null>(null)
  const [data, setData] = useState(hojeISO())
  const [angulo, setAngulo] = useState<AnguloFoto>('FRENTE')
  const tipoInvalido = arquivo !== null && !TIPOS_ACEITOS.includes(arquivo.type)

  function confirmar() {
    if (!arquivo || tipoInvalido) return
    enviar.mutate(
      { arquivo, data, angulo },
      {
        onSuccess: () => {
          setArquivo(null)
          if (campoArquivo.current) campoArquivo.current.value = ''
        },
      },
    )
  }

  return (
    <div className="flex flex-col gap-3">
      <div className="grid gap-3 sm:grid-cols-[2fr_1fr_1fr_auto] sm:items-end">
        <Campo id="foto-arquivo" rotulo="Foto (JPG, PNG ou WebP)" erro={tipoInvalido ? 'Formato não aceito' : undefined}>
          <Entrada
            ref={campoArquivo}
            id="foto-arquivo"
            type="file"
            accept={TIPOS_ACEITOS.join(',')}
            className="py-1.5"
            onChange={(e) => setArquivo(e.target.files?.[0] ?? null)}
          />
        </Campo>
        <Campo id="foto-data" rotulo="Data">
          <Entrada id="foto-data" type="date" value={data} onChange={(e) => setData(e.target.value)} />
        </Campo>
        <Campo id="foto-angulo" rotulo="Ângulo">
          <Selecao id="foto-angulo" value={angulo} onChange={(e) => setAngulo(e.target.value as AnguloFoto)}>
            {opcoes(ANGULOS_FOTO).map((o) => (
              <option key={o.valor} value={o.valor}>
                {o.rotulo}
              </option>
            ))}
          </Selecao>
        </Campo>
        <Botao disabled={!arquivo || tipoInvalido} carregando={enviar.isPending} onClick={confirmar}>
          Enviar
        </Botao>
      </div>
      {enviar.isError && (
        <Aviso tipo="erro">
          {ehErroDaApi(enviar.error, 503)
            ? 'O envio de fotos não está disponível neste servidor (armazenamento não configurado).'
            : mensagemDeErro(enviar.error)}
        </Aviso>
      )}
      {enviar.isSuccess && <Aviso tipo="sucesso">Foto enviada.</Aviso>}
    </div>
  )
}
