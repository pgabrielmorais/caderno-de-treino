# Caderno de Treino · Web

Site do Caderno de Treino: montar planos, consultar o histórico e acompanhar a evolução.
React 19 · TypeScript · Vite · TanStack Query · React Router · Tailwind.

> **Situação:** as 15 telas de [docs/FUNCIONALIDADES.md](docs/FUNCIONALIDADES.md) estão prontas e funcionando
> contra a API.

- O que é cada tecnologia (Vite, pnpm, linter...): [docs/TECNOLOGIAS.md](docs/TECNOLOGIAS.md)
- Arquitetura: [docs/ARQUITETURA.md](docs/ARQUITETURA.md)
- Pastas e convenções: [docs/ESTRUTURA-DE-PASTAS.md](docs/ESTRUTURA-DE-PASTAS.md)
- Telas e funcionalidades: [docs/FUNCIONALIDADES.md](docs/FUNCIONALIDADES.md)

## Rodar localmente

Pré-requisitos: Node.js 24 e pnpm.

```powershell
cd caderno-de-treino-web
pnpm install
pnpm dev
```

Abre em `http://localhost:5173`. Para as telas falarem com a API, suba o backend em
`http://localhost:8080` (veja o [README da API](../caderno-de-treino-api/README.md)).

Se a API estiver em outro endereço, copie `.env.example` para `.env.local` e ajuste `VITE_API_URL`.

## Comandos

| Comando | O que faz |
|---|---|
| `pnpm dev` | Servidor de desenvolvimento (recarrega ao salvar) |
| `pnpm lint` | Verifica o código com o oxlint |
| `pnpm build` | Checa os tipos e gera a versão de produção em `dist/` |
| `pnpm test` | Roda os testes (Vitest) uma vez; `pnpm test:watch` fica rodando a cada alteração |
| `pnpm gerar:api` | Gera `src/shared/api/schema.d.ts` a partir do Swagger. **A API precisa estar rodando** em `localhost:8080` |
| `pnpm preview` | Serve o conteúdo de `dist/` para conferir o build |

## Editor

No VS Code, instale a extensão **Oxc** (o linter deste projeto é o oxlint, não o ESLint).
