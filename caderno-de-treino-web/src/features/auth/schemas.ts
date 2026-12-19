/** Regras dos formulários de auth — as mesmas do Bean Validation da API (LoginRequest, RegistrarRequest...). */
import { z } from '@/shared/lib/validacao'

const senhaNova = z.string().min(8, 'A senha precisa ter pelo menos 8 caracteres').max(72, 'Máximo de 72 caracteres')

export const schemaEntrar = z.object({
  email: z.string().trim().min(1, 'Informe o e-mail'),
  senha: z.string().min(1, 'Informe a senha'),
})

export const schemaCadastro = z
  .object({
    nome: z.string().trim().min(1, 'Informe seu nome').max(100),
    email: z.email('E-mail inválido').max(255),
    senha: senhaNova,
    confirmacao: z.string(),
  })
  .refine((d) => d.senha === d.confirmacao, { path: ['confirmacao'], message: 'As senhas não conferem' })

export const schemaEsqueciSenha = z.object({ email: z.email('E-mail inválido') })

export const schemaRedefinirSenha = z
  .object({ novaSenha: senhaNova, confirmacao: z.string() })
  .refine((d) => d.novaSenha === d.confirmacao, { path: ['confirmacao'], message: 'As senhas não conferem' })

export type FormEntrar = z.infer<typeof schemaEntrar>
export type FormCadastro = z.infer<typeof schemaCadastro>
