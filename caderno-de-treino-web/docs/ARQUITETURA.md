# Caderno de Treino Web — Arquitetura

Este documento explica **como o site é construído**: quais tecnologias, como as partes conversam entre
si e com a API, e por que cada decisão foi tomada.

| Documento | Para quê |
|---|---|
| **este** | Visão geral, tecnologias, camadas, comunicação com a API, autenticação |
| [TECNOLOGIAS.md](TECNOLOGIAS.md) | O que é e para que serve cada ferramenta e biblioteca |
| [ESTRUTURA-DE-PASTAS.md](ESTRUTURA-DE-PASTAS.md) | Onde fica cada arquivo e as convenções de código |
| [FUNCIONALIDADES.md](FUNCIONALIDADES.md) | Cada tela, o que faz e quais rotas da API usa |
| [../../caderno-de-treino-api/docs/ARQUITETURA.md](../../caderno-de-treino-api/docs/ARQUITETURA.md) | Arquitetura do sistema todo e do backend |

> **Situação atual:** implementado. Todas as telas de [FUNCIONALIDADES.md](FUNCIONALIDADES.md) existem
> e seguem o que está descrito aqui.

---

## 1. Onde o web entra no sistema

```
┌──────────────────┐      HTTPS + JSON       ┌───────────────────────┐      ┌────────────┐
│  Navegador       │  ───────────────────▶   │  caderno-de-treino-api │ ───▶ │ PostgreSQL │
│  (este projeto)  │  ◀───────────────────   │  Spring Boot (8080)    │      └────────────┘
└──────────────────┘   Authorization: Bearer └───────────────────────┘
         ▲                                              ▲
         │ mesmo tipo de dado (TypeScript)               │
┌──────────────────┐                                    │
│  App mobile      │  ──────────────────────────────────┘
│  (Expo, futuro)  │
└──────────────────┘
```

- O web é uma **SPA** (*Single Page Application*): o servidor entrega um HTML quase vazio e um arquivo
  JavaScript; a partir daí, o React desenha todas as telas no navegador e só busca **dados** (JSON) na API.
- O web **não tem banco de dados próprio**. Toda informação vem da API e pertence ao usuário logado.
- Papel do web × app (definido na arquitetura do sistema):
  - **Web:** tela grande — montar planos, ver histórico, gráficos de evolução, medidas, configurações.
  - **App:** uso na academia — executar o treino, cronômetro de descanso, funcionar sem internet.
  - O web também consegue registrar um treino (útil para lançar um treino esquecido), mas não é
    otimizado para isso nem funciona offline.

---

## 2. Comparando com o backend

Se você já entende o backend, este mapa ajuda:

| Backend (Spring) | Frontend (React) | Papel |
|---|---|---|
| Módulo (`plano`, `sessao`...) | Feature (`features/plano`, `features/sessao`...) | Agrupa tudo de um assunto |
| `Controller` (recebe HTTP) | **Página** (`*Page.tsx`) | Ponto de entrada de uma rota |
| `Service` (caso de uso) | **Hook de dados** (`usePlanos`, `useCriarPlano`) | Busca/altera dados e trata o resultado |
| `Repository` (acesso ao banco) | **Funções de API** (`api.ts`) | Única camada que faz HTTP |
| DTO (`*Request`/`*Response`) | **Tipos gerados** da API (`shared/api/schema.d.ts`) | Contrato dos dados |
| Bean Validation (`@NotBlank`) | **Zod** (`schemas.ts`) | Validar antes de enviar |
| `GlobalExceptionHandler` | Tratamento de erro do cliente HTTP | Um só formato de erro |
| `SecurityConfig` | Rotas protegidas + interceptador de token | Quem pode ver o quê |
| `application.properties` | `.env.local` (`VITE_API_URL`) | Configuração por ambiente |

A ideia central é a mesma do backend: **separar a tela (o que aparece) da lógica de dados
(de onde vem e como é salvo)**.

---

## 3. Tecnologias

Já instaladas pelo gerador do projeto:

| Ferramenta | Para quê | Por que ela |
|---|---|---|
| **React 19** | Montar a interface a partir de componentes | Mesmo modelo que o app mobile (React Native) vai usar |
| **TypeScript 7** | JavaScript com tipos | Erros aparecem no editor, não no navegador do usuário |
| **Vite 8** | Servidor de desenvolvimento e build | Recarrega a tela na hora ao salvar; build rápido |
| **oxlint** | Linter (aponta erros e más práticas) | Substituto bem mais rápido do ESLint, já vem no template |

Instaladas junto com as funcionalidades (cada uma entrou quando a primeira tela precisou dela):

| Biblioteca | Para quê |
|---|---|
| **React Router** | Rotas: cada endereço (`/planos`, `/historico`) mostra uma página |
| **TanStack Query** | Buscar dados da API com cache, recarregamento e estados de "carregando"/"erro" |
| **openapi-typescript** + **openapi-fetch** | Gerar os tipos TypeScript a partir do Swagger da API e fazer chamadas tipadas |
| **React Hook Form** + **Zod** | Formulários com validação (ex.: plano de treino, medidas) |
| **Tailwind CSS** + componentes no estilo **shadcn/ui** | Estilo e componentes (botão, diálogo, campos) que ficam no projeto, em `shared/components/ui` |
| **Recharts** | Gráficos (evolução de carga, volume semanal, peso) |
| **date-fns** | Datas e fusos ("há 3 dias", início da semana) |
| **Vitest** + **Testing Library** | Testes de componentes e funções |
| ~~Prettier~~ | Ainda não instalado: fica para quando o time quiser padronizar a formatação |

Regra mantida: cada biblioteca entrou junto com o primeiro código que a usa. O projeto não tem
dependência que ninguém sabe por que está lá.

**Sobre o shadcn/ui:** em vez de rodar o instalador (`npx shadcn add`), os componentes foram escritos à
mão no mesmo estilo (classes com `cva` + função `cn`), com nomes em português (`Botao`, `Dialogo`,
`Campo`...). O diálogo usa o `<dialog>` nativo do navegador, que já cuida de Esc e do foco, então não
foi preciso instalar o Radix.

---

## 4. Camadas e fluxo de uma tela

```
  Página (rota)            ex.: PlanosPage.tsx
      │ usa
      ▼
  Componentes              ex.: <ListaDePlanos>, <FormularioPlano>      (só desenham e repassam eventos)
      │ recebem dados de
      ▼
  Hooks de dados           ex.: usePlanos(), useCriarPlano()           (TanStack Query: cache, loading, erro)
      │ chamam
      ▼
  Funções de API           ex.: listarPlanos(), criarPlano(body)       (features/plano/api.ts)
      │ usam
      ▼
  Cliente HTTP             shared/api/cliente.ts                       (URL base, token, erros, refresh)
      │
      ▼
  caderno-de-treino-api
```

Regras:

1. **Componentes não chamam `fetch`.** Eles recebem dados por *props* ou usam um hook. Isso mantém os
   componentes simples de ler, reaproveitar e testar.
2. **Só o cliente HTTP conhece a URL da API e o token.** Se o endereço ou a autenticação mudar, muda
   em um lugar só.
3. **Estado do servidor × estado da tela.** Dados que vêm da API (planos, treinos) ficam no cache do
   TanStack Query, nunca copiados para `useState`. `useState` é para coisas da tela: aba aberta,
   diálogo visível, texto sendo digitado.
4. **Os provedores ficam em `src/app/`**: `App.tsx` envolve tudo com o roteador, o `QueryClientProvider`
   e o provedor de sessão (usuário logado).
5. **Quando duas features precisam se encontrar numa tela, quem junta é o `app/`.** As dependências
   entre features seguem a mesma direção do backend (ex.: `progressao` usa `sessao`), e nunca nos dois
   sentidos. Exemplos:
   - `/treino`: `app/TreinoComSugestoes.tsx` busca a sessão aberta (feature `sessao`) e as cargas
     sugeridas da divisão (feature `progressao`) e passa tudo para `<TreinoPage>` por *props*.
   - Página de exercício e detalhe do treino recebem um "espaço" (*render prop*) que o `app/rotas.tsx`
     preenche com o gráfico de evolução / recordes da feature `estatistica`; Configurações recebe a
     seção de lembretes da feature `notificacao`.

### Exemplo do caminho completo

"Salvar um plano novo":

1. `PlanoNovoPage` mostra o `<FormularioPlano>`.
2. Ao enviar, o React Hook Form valida com o schema Zod (ex.: `repsMax >= repsMin`), igual ao que a API valida.
3. O hook `useCriarPlano()` chama `criarPlano(body)` → `POST /api/v1/planos`.
4. Sucesso: o hook invalida o cache de `planos` (a lista recarrega sozinha) e navega para `/planos/{id}`.
5. Erro 400/422: o cliente HTTP converte o `ProblemDetail` da API num erro tipado; o formulário mostra
   cada mensagem de `erros` embaixo do campo correspondente.

---

## 5. Comunicação com a API

### 5.1 Tipos gerados do Swagger

A API já descreve todas as rotas e DTOs em `http://localhost:8080/v3/api-docs`. Em vez de reescrever
os tipos à mão, um script os gera (com a API rodando):

```powershell
pnpm gerar:api     # openapi-typescript → src/shared/api/schema.d.ts
```

- O script roda o openapi-typescript com `pnpm dlx` junto com um **TypeScript 5**: ele usa a API
  JavaScript do TypeScript, que não existe no TypeScript 7 (reescrito em Go) que o projeto usa.
- **Tipo de retorno informado à mão.** O Swagger da API ainda não declara a resposta 200 de várias
  rotas (as anotações `@ApiResponse` listam só 401/404). Por isso cada função de `api.ts` diz o tipo
  de volta com um DTO de `components.schemas` (que está correto):
  ```ts
  export function buscarPlano(id: string) {
    // rota, parâmetro e corpo conferidos pelo TypeScript; o retorno vem do DTO PlanoResponse
    return dados<Plano>(api.GET('/api/v1/planos/{id}', { params: { path: { id } } }))
  }
  ```
  Os ajudantes do cliente: `dados<T>()` (lança `ErroDaApi` se der erro), `dadosOuNulo<T>()`
  (204 vira `null`) e `semConteudo()`. Quando o backend declarar as respostas 200, dá para tirar o `<T>`.

Consequência: se um DTO mudar no Java (ex.: campo renomeado), o TypeScript acusa erro em todo lugar do
web que usa o campo antigo — antes de chegar ao usuário.

### 5.2 Formato de erro

A API sempre responde erros no formato **ProblemDetail** (RFC 9457):

```json
{ "status": 400, "title": "Dados inválidos", "detail": "...", "erros": { "nome": "não pode ficar em branco" } }
```

O cliente HTTP transforma isso num `ErroDaApi` com `status`, `titulo`, `detalhe` e `erros` por campo:

| Status | O que o web faz |
|---|---|
| 400 / 422 | Mostra as mensagens nos campos do formulário (ou um aviso com `detail`) |
| 401 | Tenta renovar o token uma vez; se falhar, manda para `/entrar` |
| 404 | Página "não encontrado" (a API também responde 404 para dado de outro usuário) |
| 409 | Aviso de conflito (ex.: "já existe um treino em andamento", "registro alterado por outra pessoa — recarregue") |
| 429 | "Muitas tentativas", usando o cabeçalho `Retry-After` para dizer quanto esperar |
| 503 | Recurso indisponível (ex.: fotos sem storage configurado) |

### 5.3 Endereço e CORS

- Endereço da API em `VITE_API_URL` (arquivo `.env.local`; modelo em `.env.example`).
- O Vite roda **sempre na porta 5173** (`strictPort`), porque o CORS da API só libera essa origem em
  desenvolvimento. Em produção, a origem do site vai na variável `CORS_ALLOWED_ORIGINS` da API.

---

## 6. Autenticação

A API usa **JWT** (access token de 15 min) + **refresh token** (30 dias, uso único, com rotação).

| O quê | Onde fica no web | Por quê |
|---|---|---|
| Access token | **Memória** (variável no módulo do cliente HTTP) | Some ao fechar a aba; um script malicioso tem menos chance de levá-lo |
| Refresh token | `localStorage` | Permite continuar logado ao reabrir o navegador |
| Dados do usuário | Cache do TanStack Query (`GET /usuarios/me`) | Mesma fonte de verdade dos outros dados |

Fluxo:

1. **Login/cadastro** → API devolve os dois tokens → guarda como na tabela acima.
2. **Cada requisição** → o cliente HTTP coloca `Authorization: Bearer <access token>`.
3. **Resposta 401** → o cliente chama `POST /auth/refresh` **uma única vez** (se várias requisições
   falharem juntas, todas esperam o mesmo refresh), troca os tokens e repete a requisição original.
   Se o refresh também falhar → limpa tudo e manda para `/entrar`.
4. **Abrir o site** → se houver refresh token salvo, renova antes de mostrar as páginas protegidas.
5. **Sair** → `POST /auth/logout` + apaga os tokens + limpa o cache de dados.

> **Ponto de atenção (segurança):** refresh token no `localStorage` pode ser lido por um script
> injetado na página (ataque XSS). O React já escapa todo texto exibido, o que reduz muito esse risco.
> A alternativa mais segura é a API entregar o refresh token num **cookie `HttpOnly`**, que o JavaScript
> não consegue ler — fica registrada como melhoria futura do backend.

Rotas protegidas: um componente `<RotaProtegida>` verifica a sessão; sem sessão, redireciona para
`/entrar?voltar=/endereco-original`. Depois de entrar, `<RotaPublica>` manda de volta para esse endereço
(só aceita endereços do próprio site, nunca `//outro-site.com`).

Como ficou no código:

| Peça | Arquivo | O que faz |
|---|---|---|
| Tokens | `shared/api/tokens.ts` | Access token numa variável; refresh token no `localStorage` |
| Refresh automático | `shared/api/cliente.ts` (`fetchAutenticado`) | No 401, um único `POST /auth/refresh` compartilhado por todas as requisições que falharam; repete a original |
| Estado da sessão | `features/auth/components/ProvedorDeSessao.tsx` | `verificando` → `logado` / `deslogado`; escuta "sessão perdida" do cliente HTTP |
| Sair | `useSessao().encerrarSessao()` | `POST /auth/logout`, apaga tokens e limpa o cache |

> **Detalhe do refresh:** para repetir uma requisição, o corpo dela precisa ser lido de novo. O cliente lê
> o corpo uma vez para a memória e monta uma `Request` nova a cada envio. (`Request.clone()` não serve:
> transforma o corpo num *stream*, que o navegador não consegue enviar por HTTP/1.1.)
>
> **Trocar a senha encerra esta sessão também:** a API revoga todos os refresh tokens do usuário. Por
> isso, depois de trocar, o site sai e pede para entrar com a senha nova.

---

## 7. Datas, fusos e unidades

- A API guarda tudo em **UTC** (`Instant`, ex.: `2026-12-07T21:30:00Z`). O web converte para o
  **horário local** só na hora de exibir.
- Rotas que agrupam por dia/semana recebem `fuso` (ex.: `America/Sao_Paulo`). O web envia o fuso do
  navegador: `Intl.DateTimeFormat().resolvedOptions().timeZone`.
- Pesos vêm sempre em **kg**. Se o usuário preferir libras (`unidadePeso = LB`), o web converte só na exibição.

---

## 8. Qualidade

| Comando | O que faz |
|---|---|
| `pnpm dev` | Sobe em `http://localhost:5173` e recarrega ao salvar |
| `pnpm lint` | oxlint: erros comuns e regras dos hooks do React |
| `pnpm build` | Checa os tipos (`tsc -b`) e gera a versão de produção em `dist/` |
| `pnpm test` | Vitest: testes das funções puras (peso, datas, schemas, montagem do treino) e do refresh automático do cliente HTTP |
| `pnpm gerar:api` | Regenera os tipos a partir do Swagger (API rodando) |

A CI do GitHub ganhará um *job* para o web (mesmo esquema do backend: só roda quando algo em
`caderno-de-treino-web/` mudar).

---

## 9. Build e publicação

`pnpm build` gera arquivos estáticos (`dist/`): HTML, JS e CSS. Eles podem ser servidos por qualquer
hospedagem de site estático (Vercel, Netlify, Cloudflare Pages, S3 + CloudFront, ou um Nginx).

Um detalhe de SPA: o servidor precisa devolver o `index.html` para **qualquer** endereço
(ex.: `/planos/123`), senão recarregar a página numa rota interna dá 404.
