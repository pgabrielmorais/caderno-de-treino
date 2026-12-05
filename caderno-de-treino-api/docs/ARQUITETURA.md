# Caderno de Treino — Arquitetura

Sistema para **planejar e registrar treinos de academia**: montar planos com séries, repetições, carga e
descanso, executar o treino pelo celular e acompanhar a evolução.

O sistema tem três partes:

| Parte | Papel | Tecnologia sugerida |
|---|---|---|
| **API** (este repositório) | Regras de negócio, dados, autenticação | Spring Boot 4.2 · Java 17 · PostgreSQL |
| **Web** | Planejar treinos na tela grande, ver gráficos de evolução | React + TypeScript (Vite) |
| **App Mobile** | Usar na academia: executar o treino, timer de descanso, registrar séries | React Native (Expo) ou Flutter |

> Sugestão: se você usar React no web e React Native no app, dá para compartilhar tipos TypeScript,
> validações e o cliente HTTP entre os dois (ex.: gerando o cliente a partir do OpenAPI da API).

---

## 1. Visão geral

![Visão geral do sistema](img/01-visao-geral.svg)

- Web e app falam com a API por **REST/JSON sobre HTTPS**, enviando um **JWT** no header `Authorization`.
- A API é um **monólito modular**: um único deploy, mas com módulos bem separados por pacote.
  É o formato certo para um projeto deste tamanho; se um dia algum módulo precisar escalar sozinho,
  a separação por pacote facilita extraí-lo.
- **PostgreSQL** guarda os dados; o **Flyway** versiona o schema (`src/main/resources/db/migration`).
- **Object Storage** (MinIO no dev, S3 em produção) guarda fotos de progresso. A API só gera URLs
  pré-assinadas; o upload vai direto do cliente para o storage.
- **Push** (Firebase Cloud Messaging / Web Push) envia lembretes de treino.

### O que já existe no projeto

O `pom.xml` já tem o que é preciso para essa arquitetura: `webmvc`, `data-jpa`, `validation`, `flyway`,
`security` + `oauth2-resource-server` (validação de JWT), `postgresql`, `lombok` e `docker-compose`
(sobe o Postgres do `compose.yaml` automaticamente ao rodar a aplicação).

Dependências que vale adicionar:

- `springdoc-openapi-starter-webmvc-ui` — documentação Swagger e geração de cliente para web/app.
- `spring-boot-starter-actuator` — health check para deploy.
- `testcontainers` (postgresql) — testes de integração com banco real.

---

## 2. Organograma de módulos

![Organograma de módulos](img/02-organograma-modulos.svg)

Cada módulo é um pacote dentro de `br.com.cadernodetreino.api`:

| Grupo | Módulo | Responsabilidade |
|---|---|---|
| Identidade | `auth` | Cadastro, login, refresh token, emissão do JWT |
| | `usuario` | Perfil, preferências (kg/lb, descanso padrão) |
| Treino | `exercicio` | Catálogo global de exercícios + exercícios criados pelo usuário |
| | `plano` | Planos de treino, divisões (A/B/C…) e a prescrição de cada exercício |
| | `sessao` | Execução do treino: início, séries registradas, fim |
| | `progressao` | Sugere a carga da próxima sessão e indica quando fazer deload |
| Acompanhamento | `estatistica` | Volume por grupo muscular, recordes pessoais, 1RM estimado, frequência |
| | `corpo` | Peso, % de gordura, medidas, fotos de progresso |
| | `notificacao` | Lembretes de treino e avisos (ex.: "3 dias sem treinar") |
| Compartilhado | `config`, `security`, `exception`, `common` | Infra transversal |

**Regra de convivência entre módulos:** um módulo só usa outro pelos seus *services* públicos ou
escutando **eventos de domínio** (`ApplicationEventPublisher` + `@EventListener` /
`@TransactionalEventListener`). Nunca acessa o repositório ou as entidades internas do outro.
Exemplo: `sessao` publica `SessaoFinalizadaEvent`; `progressao` e `estatistica` reagem a ele sem que
`sessao` saiba que eles existem.

> Para garantir essa regra automaticamente, dá para adicionar o **Spring Modulith** depois — ele
> verifica em teste se algum módulo está acessando o interior de outro.

---

## 3. Camadas dentro de cada módulo

![Camadas](img/03-camadas.svg)

| Camada | Contém | Não deve |
|---|---|---|
| `api` | `@RestController`, DTOs (`record`), validação, mapeamento | Ter regra de negócio ou devolver entidade JPA |
| `application` | Services / casos de uso, `@Transactional`, publicação de eventos | Conhecer HTTP |
| `domain` | Entidades, enums, regras (ex.: cálculo de 1RM, validação de faixa de reps) | Depender de Spring Web |
| `infrastructure` | Repositórios Spring Data, clientes S3/FCM | Ter regra de negócio |

Erros seguem o padrão **ProblemDetail (RFC 9457)**, num `@RestControllerAdvice` global em `exception`.

> O papel de cada classe e os padrões de projeto usados estão em [CLASSES-E-PADROES.md](CLASSES-E-PADROES.md).

---

## 4. Modelo de dados

![Modelo de dados](img/04-modelo-dados.svg)

Ideias centrais:

- **Plano → Divisão → Exercício prescrito** é o que você *planeja* (o "caderno").
- **Sessão → Série executada** é o que você *fez* de verdade. Separar planejado de executado é o que
  permite comparar e calcular progressão.
- `exercicio.usuario_id` nulo = exercício do catálogo global (vem de uma migration de seed);
  preenchido = exercício personalizado do usuário.
- IDs **UUID**, para que o app possa criar registros offline sem conflito (ver seção 7).
- `metodo` em `exercicio_prescrito` cobre técnicas como drop set, bi-set, rest-pause e pirâmide.
  Para bi-set, use um campo `grupo` para juntar dois exercícios que são feitos em sequência.

---

## 5. Fluxo principal: executar um treino

![Fluxo de execução de treino](img/05-fluxo-sessao.svg)

O **timer de descanso roda no app**, não na API: ele precisa funcionar sem internet e com precisão de
segundos. A API só recebe o descanso real (`descanso_real_seg`) junto com a série, para estatística.

---

## 6. Features

### MVP — o essencial

1. **Cadastro e login** (JWT de acesso curto + refresh token).
2. **Catálogo de exercícios** filtrável por grupo muscular e equipamento.
3. **Planos de treino** com divisões, e para cada exercício: séries, faixa de reps, carga, descanso,
   RIR alvo e observação.
4. **Execução do treino no app**: lista do treino do dia, marcar séries, ajustar carga/reps na hora.
5. **Timer de descanso** automático ao concluir a série, com vibração/som ao terminar.
6. **Histórico**: ver sessões anteriores e "o que eu fiz da última vez" ao lado de cada exercício.

### Versão 2 — o que torna o app bom de verdade

7. **Sugestão de carga (progressão dupla)**: se você bateu o topo da faixa de reps (ex.: 3×12 numa
   faixa 8–12) em todas as séries, a próxima sessão sugere +2,5 kg (membros superiores) ou +5 kg
   (inferiores) e volta para o mínimo da faixa. Se ficou abaixo do mínimo duas sessões seguidas,
   sugere manter ou reduzir.
8. **Recordes pessoais (PRs)** automáticos: maior carga, maior volume numa série e **1RM estimado**
   pela fórmula de Epley: `1RM = carga × (1 + reps / 30)`. Avisa "novo recorde!" na hora.
9. **Volume semanal por grupo muscular** (séries válidas por semana), com gráfico na web — útil para
   ver se algum músculo está ficando para trás.
10. **Deload**: depois de N semanas (configurável, ex.: 6) ou quando a carga estagna em vários
    exercícios, sugere uma semana com ~60% do volume.
11. **Medidas corporais e peso**, com gráfico de evolução e fotos de progresso.
12. **Lembretes** nos dias de treino configurados no plano.

### Futuro — extras legais

13. **Calculadora de anilhas** no app: digita 82,5 kg e ele mostra quais anilhas colocar de cada lado.
14. **Aquecimento automático**: gera séries de aquecimento (ex.: 40%/60%/80% da carga de trabalho).
15. **Modelos de plano prontos** (ABC, Upper/Lower, Push/Pull/Legs, Full Body) para copiar e ajustar.
16. **Compartilhar plano** com outra pessoa por link.
17. **Sequência (streak)** e calendário de frequência estilo "heatmap".
18. **Exportar** histórico em CSV.
19. **Integração com Apple Health / Google Health Connect** (peso, frequência cardíaca).

---

## 7. App offline-first e sincronização

Na academia o sinal costuma ser ruim, então o app deve funcionar sem internet:

1. O app guarda o plano ativo e o histórico recente num banco local (SQLite / WatermelonDB).
2. Ao registrar uma série offline, o app **gera o UUID** e guarda numa fila local.
3. Quando a conexão volta, envia a fila. A API trata o envio como **idempotente**: se o UUID já
   existe, ignora em vez de duplicar.
4. Para baixar mudanças feitas na web, o app chama `GET /api/v1/sync?desde=<timestamp>`, que
   devolve tudo que mudou desde a última sincronização (usando `atualizado_em`).

**Como está implementado:** toda entidade nasce com UUID (`EntidadeBase`) e aceita o id enviado pelo
app; `POST` repetido com o mesmo id devolve o registro existente. A coluna `versao` (`@Version`) detecta
edições concorrentes (409). Exclusões de planos e treinos viram "lápides" em `registro_excluido`, e o
`/sync` devolve `proximoDesde` (agora − 1 min de margem) para a próxima chamada. Medidas e fotos ainda
não entram no `/sync`.

---

## 8. API REST

Todos com prefixo `/api/v1`. Documentação gerada em `/swagger-ui.html` (springdoc).
✅ = implementado · ⏳ = planejado.

| | Método | Rota | Descrição |
|---|---|---|---|
| ✅ | POST | `/auth/registrar`, `/auth/login`, `/auth/refresh`, `/auth/logout` | Conta e tokens |
| ✅ | GET / PATCH | `/usuarios/me` | Perfil e preferências |
| ✅ | GET | `/exercicios?grupo=PEITO&equipamento=&q=supino&somentePersonalizados=` | Lista/busca exercícios (paginado) |
| ✅ | GET / PUT / DELETE | `/exercicios/{id}` | Detalhe, edição e desativação (só os personalizados) |
| ✅ | POST | `/exercicios` | Cria exercício personalizado |
| ✅ | GET | `/exercicios/{id}/ultima-execucao` | Séries da última vez que fez o exercício (204 se nunca fez) |
| ✅ | GET / POST | `/planos` | Lista / cria plano completo (divisões + exercícios no mesmo corpo) |
| ✅ | GET | `/planos/ativo` | Plano ativo (204 se não houver) |
| ✅ | GET / PUT / DELETE | `/planos/{id}` | Detalhe; PUT recebe o estado final e mescla pelos ids |
| ✅ | POST | `/planos/{id}/ativar` | Define o plano ativo |
| ✅ | GET | `/treino-do-dia?data=&fuso=` | Divisão sugerida (agenda ou rodízio) + motivo |
| ✅ | POST | `/sessoes` | Inicia uma sessão (409 se já houver uma aberta) |
| ✅ | GET | `/sessoes/em-andamento` | Treino aberto (204 se não houver) |
| ✅ | GET | `/sessoes?de=&ate=&fuso=` | Histórico paginado |
| ✅ | GET / DELETE | `/sessoes/{id}` | Detalhe com séries / excluir (descartar) |
| ✅ | POST | `/sessoes/{id}/series` | Registra uma série |
| ✅ | PUT / DELETE | `/sessoes/{id}/series/{serieId}` | Corrige / remove uma série |
| ✅ | POST | `/sessoes/{id}/finalizar` | Finaliza (RPE e observação opcionais) |
| ✅ | GET | `/treino-do-dia?data=&fuso=&divisaoId=` | Inclui cargas sugeridas (progressão dupla) e aviso de deload |
| ✅ | GET | `/estatisticas/recordes`, `/estatisticas/recordes/sessao/{sessaoId}` | PRs por exercício / PRs batidos num treino |
| ✅ | GET | `/estatisticas/volume-semanal?semanas=&fuso=` | Treinos, volume total e por grupo muscular por semana |
| ✅ | GET | `/estatisticas/exercicios/{id}/evolucao?de=&ate=` | Melhor carga e 1RM estimado por treino |
| ✅ | GET | `/estatisticas/frequencia?dias=` | Dias treinados no período |
| ✅ | GET / POST | `/medidas` | Peso, % de gordura e medidas (POST faz upsert por data) |
| ✅ | PUT / DELETE | `/medidas/{id}` | Corrige / exclui medição |
| ✅ | POST / GET | `/medidas/fotos` | URL pré-assinada para enviar foto direto ao storage / lista com URLs de exibição |
| ✅ | DELETE | `/medidas/fotos/{id}` | Exclui foto (registro e arquivo) |
| ✅ | GET | `/sync?desde=` | Mudanças (e exclusões) para o app offline |
| ✅ | POST / DELETE | `/notificacoes/dispositivos` | Registra token de push (upsert) / remove no logout |
| ✅ | GET / POST | `/notificacoes/lembretes` | Lembretes semanais (dia + horário + fuso) |
| ✅ | PUT / DELETE | `/notificacoes/lembretes/{id}` | Altera / exclui lembrete |
| ✅ | GET / PUT | `/notificacoes/preferencias` | Aviso de "X dias sem treinar" |
| ✅ | POST | `/auth/esqueci-senha`, `/auth/redefinir-senha` | Recuperação de senha por e-mail (link de 30 min) |
| ✅ | PUT | `/usuarios/me/senha` | Troca a senha (encerra as outras sessões) |
| ✅ | DELETE | `/usuarios/me` | Exclui a conta e todos os dados (pede a senha) |
| ✅ | GET | `/actuator/health`, `/actuator/info` | Saúde da API (sem prefixo `/api/v1`, sem token) |

---

## 9. Segurança

- O projeto já usa **OAuth2 Resource Server**, ou seja, a API valida JWTs. Falta decidir quem emite:
  - **Opção simples (recomendada para começar):** o próprio módulo `auth` emite o JWT, assinado com
    uma chave RSA (`NimbusJwtEncoder`), e o resource server valida com a chave pública.
    Senhas com `BCryptPasswordEncoder`.
  - **Opção completa:** Keycloak no `compose.yaml` como servidor de identidade (login social,
    recuperação de senha prontos). Mais peças para manter.
- Access token curto (15 min) + refresh token longo, guardado no banco para poder revogar.
- **Todo dado pertence a um usuário**: os services sempre filtram por `usuario_id` do token, para que
  ninguém acesse o plano de outra pessoa trocando o ID na URL.
- CORS liberado só para a origem do web app.
- Credenciais do `compose.yaml` (`myuser` / `secret`) servem só para dev; em produção vêm de
  variáveis de ambiente.

---

## 10. Estrutura de pastas sugerida

```
src/main/java/br/com/cadernodetreino/api/
├─ CadernoDeTreinoApiApplication.java
├─ auth/
├─ usuario/
├─ exercicio/
├─ plano/
│  ├─ api/
│  ├─ application/
│  ├─ domain/
│  └─ infrastructure/
├─ sessao/
├─ progressao/
├─ estatistica/
├─ corpo/
├─ notificacao/
├─ sincronizacao/
└─ shared/
   ├─ config/
   ├─ security/
   ├─ exception/
   ├─ armazenamento/   (fotos: S3 / MinIO)
   ├─ email/
   └─ common/

src/main/resources/
├─ application.properties
└─ db/migration/
   ├─ V1__usuario.sql
   ├─ V2__exercicio.sql
   ├─ V3__seed_exercicios.sql
   ├─ V4__plano.sql
   ├─ V5__sessao.sql
   ├─ V6__versao_e_sincronizacao.sql
   ├─ V7__progressao_estatistica.sql
   ├─ V8__corpo.sql
   ├─ V9__notificacao.sql
   └─ V10__redefinicao_senha.sql
```

---

## 11. Ordem sugerida de implementação

1. `shared` (config, exception handler) + `auth`/`usuario` com JWT funcionando.
2. `exercicio` com seed do catálogo.
3. `plano` (CRUD completo de planos, divisões e exercícios prescritos).
4. `sessao` (iniciar, registrar séries, finalizar) — aqui o app já é usável na academia.
5. `estatistica` (PRs, 1RM, volume) e `progressao` (sugestão de carga) via eventos.
6. `corpo` e `notificacao`.
7. Sincronização offline.
