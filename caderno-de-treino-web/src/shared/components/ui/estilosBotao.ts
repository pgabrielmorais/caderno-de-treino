import { cva, type VariantProps } from 'class-variance-authority'

/**
 * Botão padrão do site, no estilo do shadcn/ui: as "variantes" (cva) definem as classes de cada tipo.
 * (Fica num arquivo separado do componente para o "recarregar ao salvar" do Vite funcionar.)
 */
export const estilosBotao = cva(
  'inline-flex items-center justify-center gap-2 rounded-lg font-medium transition-colors ' +
    'focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primaria ' +
    'disabled:pointer-events-none disabled:opacity-50 cursor-pointer whitespace-nowrap',
  {
    variants: {
      variante: {
        primario: 'bg-primaria text-primaria-texto hover:bg-primaria-escura',
        secundario: 'border border-borda bg-superficie text-texto hover:bg-destaque',
        fantasma: 'text-texto hover:bg-destaque',
        perigo: 'bg-perigo text-white hover:opacity-90',
      },
      tamanho: {
        padrao: 'h-10 px-4 text-sm',
        pequeno: 'h-8 px-3 text-sm',
        icone: 'h-9 w-9',
      },
    },
    defaultVariants: { variante: 'primario', tamanho: 'padrao' },
  },
)

/** Mesmo visual do botão, para usar em links: <Link className={classesDeBotao()}>. */
export function classesDeBotao(opcoes?: VariantProps<typeof estilosBotao>) {
  return estilosBotao(opcoes)
}
