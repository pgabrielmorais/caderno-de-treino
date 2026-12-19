# Funcionalidades e telas

O que o site faz, tela por tela, e quais rotas da API cada uma usa. Todas as rotas da API têm o
prefixo `/api/v1` (omitido nas tabelas). ✅ = pronto no web · ⏳ = planejado.

> Todas as telas abaixo estão implementadas e foram testadas no navegador contra a API rodando
> localmente (7/12/2026). As rotas também podem ser testadas no Swagger (`http://localhost:8080/swagger-ui.html`).

---

## 1. Mapa de telas

| Endereço | Tela | Acesso |
|---|---|---|
| `/entrar` | Login | público |
| `/cadastro` | Criar conta | público |
| `/esqueci-senha` | Pedir link de redefinição | público |
| `/redefinir-senha?token=` | Criar senha nova (link do e-mail) | público |
| `/` | **Hoje**: treino do dia e cargas sugeridas | logado |
| `/treino` | Treino em andamento | logado |
| `/historico` | Lista de treinos | logado |
| `/historico/:id` | Detalhe de um treino | logado |
| `/planos` | Meus planos | logado |
| `/planos/novo` · `/planos/:id` | Criar / ver e editar plano | logado |
| `/exercicios` | Catálogo de exercícios | logado |
| `/exercicios/:id` | Detalhe e evolução do exercício | logado |
| `/progresso` | Recordes, volume e frequência | logado |
| `/corpo` | Peso, medidas e fotos | logado |
| `/configuracoes` | Perfil, senha, lembretes, excluir conta | logado |

---

## 2. Funcionalidades por feature

### `auth` — entrar e recuperar acesso

| | Tela / ação | API |
|---|---|---|
| ✅ | Login com e-mail e senha | `POST /auth/login` (429 após 5 erros em 15 min) |
| ✅ | Cadastro (nome, e-mail, senha ≥ 8) — já entra logado | `POST /auth/registrar` |
| ✅ | Renovação automática do token | `POST /auth/refresh` |
| ✅ | Sair | `POST /auth/logout` |
| ✅ | Esqueci a senha (sempre mostra "se o e-mail existir, enviamos um link") | `POST /auth/esqueci-senha` |
| ✅ | Redefinir senha a partir do link | `POST /auth/redefinir-senha` |

### `usuario` — perfil e conta

| | Tela / ação | API |
|---|---|---|
| ✅ | Ver e editar perfil (nome, kg/lb, descanso padrão) | `GET` / `PATCH /usuarios/me` |
| ✅ | Trocar senha (encerra as outras sessões) | `PUT /usuarios/me/senha` |
| ✅ | Excluir conta, com confirmação e senha | `DELETE /usuarios/me` |

### `progressao` — tela inicial "Hoje"

| | Tela / ação | API |
|---|---|---|
| ✅ | Qual treino fazer hoje (pela agenda ou pelo rodízio A→B→C) e o motivo | `GET /treino-do-dia?fuso=` |
| ✅ | Escolher outra divisão do plano | `GET /treino-do-dia?divisaoId=` |
| ✅ | Carga e repetições sugeridas para cada exercício (progressão dupla) | incluído no `/treino-do-dia` |
| ✅ | Aviso de deload recomendado | incluído no `/treino-do-dia` |
| ✅ | Botão "Começar treino" (ou "Continuar", se já houver um aberto) | `POST /sessoes` |

### `sessao` — executar e consultar treinos

| | Tela / ação | API |
|---|---|---|
| ✅ | Treino em andamento: exercícios do plano, séries feitas e sugeridas | `GET /sessoes/em-andamento` |
| ✅ | Registrar série (reps, carga, RIR, tipo: aquecimento/trabalho/drop/falha) | `POST /sessoes/{id}/series` |
| ✅ | "Última vez" de cada exercício, para comparar | `GET /exercicios/{id}/ultima-execucao` |
| ✅ | Corrigir ou remover série | `PUT` / `DELETE /sessoes/{id}/series/{serieId}` |
| ✅ | Finalizar (nota de esforço 1–10 e observação) + resumo com recordes batidos | `POST /sessoes/{id}/finalizar` → `GET /estatisticas/recordes/sessao/{id}` |
| ✅ | Descartar treino | `DELETE /sessoes/{id}` |
| ✅ | Treino livre (sem plano) | `POST /sessoes` sem `divisaoId` |
| ✅ | Histórico paginado, filtro por período | `GET /sessoes?de=&ate=&fuso=` |
| ✅ | Detalhe de um treino passado | `GET /sessoes/{id}` |

### `plano` — montar a rotina

| | Tela / ação | API |
|---|---|---|
| ✅ | Lista de planos, com destaque para o ativo | `GET /planos`, `GET /planos/ativo` |
| ✅ | Criar plano: nome, objetivo, datas, semanas até o deload | `POST /planos` |
| ✅ | Editor de divisões (Treino A, B, C...) com dias da semana | (mesmo corpo do plano) |
| ✅ | Exercícios de cada divisão: séries, faixa de reps, carga, descanso, RIR, método, incremento | (mesmo corpo do plano) |
| ✅ | Reordenar exercícios (arrastar pela alça ⋮⋮, ou botões ↑ ↓ no teclado/celular) | (ordem da lista no `PUT`) |
| ✅ | Editar plano (mantém o histórico: itens com `id` são preservados) | `PUT /planos/{id}` |
| ✅ | Ativar plano | `POST /planos/{id}/ativar` |
| ✅ | Excluir plano | `DELETE /planos/{id}` |

### `exercicio` — catálogo

| | Tela / ação | API |
|---|---|---|
| ✅ | Busca com filtros (grupo muscular, equipamento, texto) | `GET /exercicios?grupo=&equipamento=&q=` |
| ✅ | Seletor de exercício (usado dentro do editor de plano e do treino livre) | mesma rota |
| ✅ | Criar e editar exercício personalizado | `POST` / `PUT /exercicios/{id}` |
| ✅ | Desativar exercício personalizado | `DELETE /exercicios/{id}` |
| ✅ | Detalhe com gráfico de evolução (melhor carga e 1RM estimado) | `GET /estatisticas/exercicios/{id}/evolucao` |

### `estatistica` — progresso

| | Tela / ação | API |
|---|---|---|
| ✅ | Recordes pessoais por exercício | `GET /estatisticas/recordes` |
| ✅ | Volume semanal (total e por grupo muscular) — gráfico de barras | `GET /estatisticas/volume-semanal?semanas=&fuso=` |
| ✅ | Frequência (dias treinados, estilo "calendário") | `GET /estatisticas/frequencia?dias=` |

### `corpo` — medidas e fotos

| | Tela / ação | API |
|---|---|---|
| ✅ | Registrar peso e medidas do dia | `POST /medidas` |
| ✅ | Gráfico do peso e tabela das medidas | `GET /medidas?de=&ate=` |
| ✅ | Corrigir / excluir medição | `PUT` / `DELETE /medidas/{id}` |
| ✅ | Enviar foto: pede URL à API e envia o arquivo **direto para o storage** (sem storage configurado, a API responde 503 e a tela avisa) | `POST /medidas/fotos` → `PUT` na `uploadUrl` |
| ✅ | Galeria por data e ângulo, comparação lado a lado | `GET /medidas/fotos` |
| ✅ | Excluir foto | `DELETE /medidas/fotos/{id}` |

### `notificacao` — lembretes

| | Tela / ação | API |
|---|---|---|
| ✅ | Lembretes semanais (dia + horário, no fuso do navegador) | `GET` / `POST` / `PUT` / `DELETE /notificacoes/lembretes` |
| ✅ | Aviso de "X dias sem treinar" (ligar/desligar, quantos dias) | `GET` / `PUT /notificacoes/preferencias` |

> Os lembretes chegam por push no **app**. No web, a configuração existe, mas receber notificação no
> navegador (Web Push) fica para depois.

---

## 3. Ordem de implementação (seguida)

1. **Base**: rotas, layout, cliente HTTP, tratamento de erros, Tailwind + shadcn/ui.
2. **`auth`**: entrar, cadastro, sessão, rota protegida, sair.
3. **`exercicio`**: catálogo e seletor (o editor de plano depende dele).
4. **`plano`**: criar, editar e ativar — o primeiro fluxo realmente útil.
5. **`progressao` + `sessao`**: tela "Hoje", executar treino e histórico.
6. **`estatistica`**: recordes e gráficos.
7. **`usuario`**: configurações, senha, excluir conta, esqueci a senha.
8. **`corpo`** e **`notificacao`**.

---

## 4. Fora do web (ficam no app mobile)

- Funcionar sem internet (fila de séries + `GET /sync`).
- Cronômetro de descanso com vibração/som em segundo plano.
- Receber notificações push.
