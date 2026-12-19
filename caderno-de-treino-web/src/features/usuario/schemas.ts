/** Regras dos formulários de configurações (mesmas da API). */
import { numeroObrigatorio, z } from '@/shared/lib/validacao'

export const schemaPerfil = z.object({
  nome: z.string().trim().min(1, 'Informe seu nome').max(100),
  unidadePeso: z.enum(['KG', 'LB']),
  descansoPadraoSeg: numeroObrigatorio(z.number().int().min(0).max(900)),
})

export const schemaSenha = z
  .object({
    senhaAtual: z.string().min(1, 'Informe a senha atual'),
    novaSenha: z.string().min(8, 'A senha precisa ter pelo menos 8 caracteres').max(72),
    confirmacao: z.string(),
  })
  .refine((d) => d.novaSenha === d.confirmacao, { path: ['confirmacao'], message: 'As senhas não conferem' })

export type FormPerfilEntrada = z.input<typeof schemaPerfil>
export type FormPerfil = z.output<typeof schemaPerfil>
export type FormSenha = z.infer<typeof schemaSenha>
