# Estrutura de pastas e convenções

Como os arquivos do `caderno-de-treino-web` são organizados e quais regras seguir ao criar um novo.
Para a visão geral, veja [ARQUITETURA.md](ARQUITETURA.md).

---

## 1. A raiz do projeto

```
caderno-de-treino-web/
├─ docs/                  ← esta documentação
├─ public/                ← arquivos servidos como estão (favicon). Endereço: /favicon.svg
├─ src/                   ← todo o código do site (detalhado abaixo)
├─ index.html             ← única página HTML; carrega src/main.tsx
├─ package.json           ← dependências e scripts (pnpm dev, build, lint, test, gerar:api)
├─ pnpm-lock.yaml         ← versões EXATAS instaladas (vai para o Git; nunca edite à mão)
├─ vite.config.ts         ← Vite: React + Tailwind, atalho "@", porta 5173, divisão do build, Vitest
├─ tsconfig*.json         ← regras do TypeScript (app = código do site; node = vite.config)
├─ .oxlintrc.json         ← regras do linter
├─ .env.example           ← modelo das variáveis de ambiente (copie para .env.local)
└─ .gitignore             ← node_modules, dist, .env.local... ficam fora do Git
```

`node_modules/` (bibliotecas baixadas) e `dist/` (resultado do build) são gerados — nunca edite nem
versione.

---

## 2. Dentro de `src/`: organização por funcionalidade

```
src/
├─ main.tsx               ← ponto de entrada: monta o React na <div id="root">
├─ index.css              ← estilos globais
├─ vite-env.d.ts          ← tipos das variáveis de ambiente (VITE_API_URL)
│
├─ app/                   ← "cola" da aplicação: o que vale para o site inteiro
│  ├─ App.tsx             ← componente raiz e provedores (rotas, cache, sessão)
│  ├─ rotas.tsx           ← mapa endereço → página (e encaixe entre features, veja a seção 4)
│  ├─ Layout.tsx          ← menu, cabeçalho e área de conteúdo das páginas logadas
│  ├─ queryClient.ts      ← configuração do cache do TanStack Query
│  ├─ TreinoComSugestoes.tsx ← /treino: junta o treino aberto (sessao) com as sugestões (progressao)
│  └─ PaginaNaoEncontrada.tsx ← 404
│
├─ features/              ← uma pasta por assunto, com os MESMOS nomes dos módulos do backend
│  ├─ auth/               ← entrar, cadastrar, esqueci/redefinir senha, sessão e tokens
│  ├─ usuario/            ← perfil, preferências, trocar senha, excluir conta
│  ├─ exercicio/          ← catálogo e exercícios personalizados
│  ├─ plano/              ← planos, divisões (A/B/C) e exercícios prescritos
│  ├─ sessao/             ← executar treino, registrar séries, histórico
│  ├─ progressao/         ← treino do dia e cargas sugeridas (tela inicial)
│  ├─ estatistica/        ← recordes, volume semanal, evolução, frequência
│  ├─ corpo/              ← peso, medidas e fotos de progresso
│  └─ notificacao/        ← lembretes de treino e aviso de inatividade
│
├─ shared/                ← peças reutilizadas por várias features (sem regra de negócio)
│  ├─ api/                ← cliente.ts (HTTP + refresh), erros.ts (ErroDaApi), tokens.ts,
│  │                         schema.d.ts (gerado do Swagger — não edite à mão), index.ts
│  ├─ components/
│  │  ├─ ui/              ← componentes visuais genéricos no estilo shadcn/ui: Botao, Campos (Entrada,
│  │  │                      Selecao, Campo...), Cartao, Aviso, Selo, Dialogo, DialogoConfirmacao,
│  │  │                      Estados (Carregando, ErroAoCarregar, EstadoVazio), Paginacao,
│  │  │                      TabelaDoGrafico, graficos.ts (cores/eixos dos gráficos)
│  │  └─ layout/          ← Pagina (título + ações + conteúdo)
│  ├─ hooks/              ← hooks genéricos (useDebounce)
│  └─ lib/                ← funções puras: datas, peso (kg↔lb), numeros, rotulos (enums em português),
│                            validacao (Zod em português), formulario (erros da API nos campos), utils (cn)
│
└─ assets/                ← imagens e ícones importados pelo código (vazia por enquanto)
```

> A pasta `assets/` tem um arquivo `.gitkeep`: o Git não guarda pasta vazia, e ele só serve para a
> pasta existir no repositório. Apague o `.gitkeep` quando a pasta ganhar o primeiro arquivo.

### Por que "por funcionalidade" e não "por tipo"?

A alternativa comum é separar por tipo (`components/`, `hooks/`, `services/`, `pages/`). Funciona em
projetos pequenos, mas com o tempo o código de **um** assunto (ex.: planos) fica espalhado em cinco
pastas. Agrupando por funcionalidade:

- tudo de "planos" fica junto, como no módulo `plano` do backend;
- apagar ou mudar uma funcionalidade mexe numa pasta só;
- fica claro o que é específico (`features/`) e o que é genérico (`shared/`).

---

## 3. Dentro de uma feature

Como `features/plano/` ficou (os arquivos aparecem conforme forem necessários; os tipos da API são
reexportados no próprio `api.ts`, ex.: `export type Plano = Esquemas['PlanoResponse']`):

```
features/plano/
├─ api.ts                 ← funções que chamam a API: listarPlanos, buscarPlano, criarPlano...
├─ hooks.ts               ← hooks do TanStack Query: usePlanos, usePlano, useSalvarPlano...
├─ schemas.ts             ← schemas Zod do formulário + conversão formulário ↔ API
├─ schemas.test.ts        ← testes (Vitest) das regras e conversões
├─ components/
│  ├─ CartaoPlano.tsx
│  ├─ FormularioPlano.tsx
│  ├─ EditorDivisao.tsx
│  └─ LinhaPrescricao.tsx
├─ pages/
│  ├─ PlanosPage.tsx      ← /planos
│  ├─ PlanoNovoPage.tsx   ← /planos/novo
│  └─ PlanoPage.tsx       ← /planos/:id
└─ index.ts               ← "porta" da feature: o que outras partes podem importar
```

Equivalência com o backend: `api.ts` ≈ Repository, `hooks.ts` ≈ Service, `pages/` ≈ Controller,
`schemas.ts` ≈ validação do DTO, `index.ts` ≈ API pública do módulo (Facade).

---

## 4. Regras de dependência

```
app/  ──▶  features/  ──▶  shared/
```

1. `shared/` **não importa** nada de `features/` nem de `app/` (é a base).
2. Uma feature **não importa os arquivos internos de outra**. Se `sessao` precisa de algo de `plano`,
   importa pelo `index.ts` de `plano` (`import { usePlanoAtivo } from '@/features/plano'`).
   É a mesma regra do backend: módulos conversam só pela API pública.
3. Só `app/` conhece todas as features (para montar as rotas e o menu).
4. Use sempre o atalho `@/` em imports entre pastas: `@/shared/lib/peso`, não `../../../shared/...`.
5. **Sem ciclos entre features.** Se A importa B, B nunca importa A. As setas seguem o backend:

   ```
   progressao ──▶ sessao ──▶ exercicio ──▶ usuario ──▶ auth
        └──────▶ plano ──────┘
   estatistica ──▶ usuario        corpo ──▶ usuario        notificacao (sozinha)
   ```

   Quando uma tela precisa de duas features "no sentido contrário", o `app/` junta as duas:
   `app/TreinoComSugestoes.tsx` (sessão + sugestões de carga) ou um *render prop* preenchido em
   `app/rotas.tsx` (ex.: `<ExercicioPage grafico={(id) => <GraficoEvolucao exercicioId={id} />} />`).

---

## 5. Convenções de código

### Nomes

| O quê | Padrão | Exemplo |
|---|---|---|
| Componente | `PascalCase.tsx`, um por arquivo, nome = arquivo | `CartaoPlano.tsx` → `export function CartaoPlano` |
| Página | termina em `Page` | `HistoricoPage.tsx` |
| Hook | começa com `use` | `useTreinoDoDia` |
| Funções de API | verbo + recurso, em português | `listarPlanos`, `registrarSerie`, `finalizarSessao` |
| Funções e variáveis | `camelCase` | `volumeTotal`, `formatarData` |
| Tipos | `PascalCase` | `Plano`, `SerieForm` |
| Pastas | minúsculas, nome do módulo do backend | `features/estatistica` |

O código fica em **português** (como no backend), menos as palavras reservadas e os nomes das bibliotecas.

### Componentes

- **Exportação nomeada** (`export function X`), não `export default`: o nome fica igual em todo lugar e
  o editor acha os usos com mais facilidade.
- **Componente pequeno.** Passou de ~150 linhas ou faz duas coisas? Divida.
- **Props tipadas** com um `type` logo acima do componente:
  ```tsx
  type CartaoPlanoProps = { plano: Plano; aoAtivar: (id: string) => void }
  export function CartaoPlano({ plano, aoAtivar }: CartaoPlanoProps) { ... }
  ```
- Eventos que o componente "avisa para cima" começam com `ao`: `aoSalvar`, `aoCancelar`, `aoAtivar`.

### Dados da API

- **Chaves de cache** do TanStack Query começam pelo nome da feature: `['planos']`, `['planos', id]`,
  `['sessoes', { de, ate }]`. Depois de alterar algo, invalide a chave da lista.
- **Ids gerados no navegador** (`crypto.randomUUID()`) ao criar planos e séries: a API aceita o id
  enviado e ignora repetições. Assim, clicar duas vezes em "Salvar" não duplica nada.
- **Campo `versao`**: ao editar, envie a `versao` que veio da API. Se outra pessoa (ou o app) alterou
  antes, a API responde 409 e a tela pede para recarregar.

### Estilo

- Tailwind direto no componente (`className="flex gap-2"`). Sem arquivos `.css` por componente.
- Cores e espaçamentos vêm do tema (não escreva `#3b82f6` solto no código).
- Toda tela precisa funcionar a partir de **360px** de largura (celular).

### Acessibilidade (mínimo)

- Todo campo de formulário tem `<label>`.
- Botão de ícone tem texto para leitor de tela (`aria-label="Excluir série"`).
- Dá para usar o site só com o teclado (Tab/Enter/Esc).

---

## 6. Receita: criar uma funcionalidade nova

1. Crie (ou abra) a pasta `src/features/<modulo>/`.
2. Gere os tipos da API atualizados (`pnpm gerar:api`) se a rota for nova.
3. `api.ts`: uma função por rota que a tela usa.
4. `hooks.ts`: um hook por consulta/ação, chamando as funções do `api.ts`.
5. `components/`: os pedaços visuais, recebendo dados por props.
6. `pages/`: a página que junta hooks + componentes.
7. Registre a rota em `src/app/rotas.tsx` (e no menu, se for o caso).
8. Exporte no `index.ts` só o que outras features precisarem.
9. `pnpm lint` e `pnpm build` sem erros antes do commit.
