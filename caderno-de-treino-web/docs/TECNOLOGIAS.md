# Tecnologias do projeto web

O que é e para que serve cada ferramenta do `caderno-de-treino-web`, em poucas palavras.
Para ver como elas se encaixam, leia [ARQUITETURA.md](ARQUITETURA.md).

---

## 1. Ferramentas instaladas na máquina

| Ferramenta | O que é | Para que serve aqui |
|---|---|---|
| **Node.js** | Programa que roda JavaScript fora do navegador | Roda as ferramentas de desenvolvimento (Vite, TypeScript, linter). O site em si roda no navegador, não no Node |
| **pnpm** | Gerenciador de pacotes (como o Maven do backend) | Baixa as bibliotecas listadas no `package.json` (`pnpm install`) e roda os scripts (`pnpm dev`). Mais rápido e econômico em disco que o `npm`: guarda cada biblioteca uma vez só e reaproveita entre projetos |
| **VS Code** | Editor de código | Escrever o código do site, com autocompletar e erros na hora. O IntelliJ continua para o backend |
| **Git** | Controle de versão | Guardar o histórico das mudanças e enviar para o GitHub |

---

## 2. O que já está no projeto

### Base do site

| Tecnologia | O que é | Para que serve aqui |
|---|---|---|
| **React** | Biblioteca para montar telas a partir de **componentes** (pedaços reutilizáveis, como "botão" ou "cartão de plano") | Desenhar todas as telas. Quando um dado muda, o React atualiza só a parte da tela afetada. É a mesma base do app mobile (React Native) |
| **TypeScript** | JavaScript com **tipos** (dizer que um campo é texto, número, data...) | Pegar erros enquanto você escreve, e não quando o usuário usa. Ex.: avisar que `plano.nomee` não existe. É o equivalente à checagem de tipos do Java |
| **HTML / CSS** | Estrutura e aparência da página | O `index.html` só tem uma `<div id="root">`, onde o React desenha tudo. O CSS define cores, espaçamentos e layout |

### Ferramentas de desenvolvimento

| Tecnologia | O que é | Para que serve aqui |
|---|---|---|
| **Vite** | Servidor de desenvolvimento e empacotador (*bundler*) | **`pnpm dev`:** sobe o site em `localhost:5173` e atualiza o navegador na hora em que você salva. **`pnpm build`:** junta e comprime todo o código em poucos arquivos (`dist/`) para publicar |
| **@vitejs/plugin-react** | Extensão do Vite para React | Ensina o Vite a entender JSX (o "HTML dentro do JavaScript" dos componentes) e manter o estado da tela ao recarregar |
| **oxlint** (o *linter*) | Ferramenta que lê o código procurando erros e más práticas, **sem executá-lo** | Avisar sobre variável não usada, uso errado dos *hooks* do React e bugs comuns. Roda com `pnpm lint`. Faz o mesmo papel do ESLint, mas é muito mais rápido |
| **tsc** (compilador do TypeScript) | Verificador de tipos | Roda dentro do `pnpm build` e impede gerar o site se houver erro de tipo |
| **@types/...** | Descrições de tipos de bibliotecas | Permitem ao TypeScript conhecer os tipos do React e do Node |

### Arquivos de configuração

| Arquivo | Para que serve |
|---|---|
| `package.json` | Nome do projeto, bibliotecas usadas e scripts (`dev`, `build`, `lint`). É o "pom.xml" do front-end |
| `pnpm-lock.yaml` | Versões **exatas** de cada biblioteca instalada, para todos terem o mesmo resultado. Gerado pelo pnpm; não edite à mão |
| `vite.config.ts` | Configuração do Vite: plugins do React e do Tailwind, atalho `@/` para `src/`, porta 5173, divisão do build em arquivos (bibliotecas, React, gráficos) e configuração do Vitest |
| `tsconfig.json` (e `.app` / `.node`) | Regras do TypeScript: o quão rígido ele é e onde ficam os arquivos |
| `.oxlintrc.json` | Quais regras o linter aplica |
| `.env.example` → `.env.local` | Variáveis de ambiente (ex.: endereço da API). Só as que começam com `VITE_` chegam ao navegador |

---

## 3. Bibliotecas das funcionalidades

Cada uma entrou junto com a primeira tela que precisou dela.

| Tecnologia | O que é | Onde é usada aqui |
|---|---|---|
| **React Router 8** | Biblioteca de rotas | `app/rotas.tsx`: cada endereço (`/planos`, `/historico`) mostra uma página, sem recarregar o site |
| **TanStack Query 5** | Gerenciador de dados vindos do servidor | `features/*/hooks.ts`: busca, cache, "carregando"/"erro" e recarregar listas depois de salvar |
| **openapi-typescript** | Gerador de tipos | `pnpm gerar:api` lê o Swagger e cria `shared/api/schema.d.ts`. Roda com `pnpm dlx` + TypeScript 5 (não é dependência do projeto: ele não funciona com o TypeScript 7) |
| **openapi-fetch** | Cliente HTTP tipado | `shared/api/cliente.ts`: rota com erro de digitação vira erro de build |
| **React Hook Form** + **@hookform/resolvers** | Biblioteca de formulários | Todos os formulários (plano, série, medidas, login...) |
| **Zod 4** | Validação de dados | `features/*/schemas.ts`: as mesmas regras do Bean Validation da API, com mensagens em português |
| **Tailwind CSS 4** | CSS por classes prontas | Estilo direto no componente; cores do tema em `src/index.css` (modo escuro automático) |
| **class-variance-authority**, **clsx**, **tailwind-merge** | Ajudantes de classes CSS | Variantes dos componentes (`<Botao variante="perigo">`) e a função `cn()`, o mesmo esquema do shadcn/ui |
| **lucide-react** | Ícones | Ícones do menu e dos botões |
| **Recharts 3** | Biblioteca de gráficos | Volume semanal, evolução do exercício e peso |
| **date-fns 4** | Funções de data | `shared/lib/datas.ts`: formatar datas, "há 3 dias", calendário de frequência |
| **Vitest** + **Testing Library** + **jsdom** | Ferramentas de teste | `pnpm test`; arquivos `*.test.ts` ficam ao lado do código testado |

Ainda não instalados:

- **shadcn/ui (instalador)**: os componentes de `shared/components/ui` seguem o estilo do shadcn/ui, mas
  foram escritos à mão em português. Se um dia precisar de um componente complexo (menu suspenso,
  calendário), dá para trazê-lo com o instalador do shadcn.
- **Prettier**: formatação automática; fica para quando o time quiser padronizar.

## 4. Comparação rápida com o backend

| No backend (Java) | No front-end |
|---|---|
| JDK | Node.js |
| Maven (`mvnw`) | pnpm |
| `pom.xml` | `package.json` |
| Spring Boot | React + Vite |
| Compilador `javac` | TypeScript (`tsc`) |
| Bean Validation | Zod |
| JUnit | Vitest |
| `application.properties` | `.env.local` |
