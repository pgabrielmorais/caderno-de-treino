/// <reference types="vite/client" />

/**
 * Tipos das variáveis de ambiente (arquivo .env.local). Assim o editor autocompleta
 * import.meta.env.VITE_API_URL e o TypeScript sabe que é um texto.
 */
interface ImportMetaEnv {
  readonly VITE_API_URL: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
