# Classes, camadas e padrões de projeto

Este documento responde três perguntas:

1. **Como o projeto está organizado** (módulos e camadas: controller, service, domínio, repositório);
2. **O que faz cada classe Java**;
3. **Quais padrões de projeto são usados**, onde e por quê.

Outros documentos:

| Documento | Para quê |
|---|---|
| [ARQUITETURA.md](ARQUITETURA.md) | Visão do sistema todo (web, app, API), features, endpoints, roadmap |
| [GUIA-DO-CODIGO.md](GUIA-DO-CODIGO.md) | Passeio didático e detalhado por `shared`, `auth` e `usuario`, com conceitos de Spring |
| **este** | Mapa de todas as classes e dos padrões de projeto |
| [../database/README.md](../database/README.md) | Banco de dados e migrations |

---

## 1. Estilo arquitetural: monólito modular em camadas

O projeto é **um único executável Spring Boot** (um monólito), mas dividido em **módulos por
assunto do negócio**, e não por tipo técnico:

```
br.com.cadernodetreino.api
├─ shared/      infraestrutura comum: segurança, erros, configuração, classes base
├─ auth/        login, tokens JWT, refresh token
├─ usuario/     perfil e preferências
├─ exercicio/   catálogo de exercícios (globais + personalizados)
├─ plano/       o que você PRETENDE fazer: plano → divisões (A/B/C) → exercícios prescritos
└─ sessao/      o que você REALMENTE fez: treino → séries; treino do dia; histórico
```

**Por que por assunto e não por tipo** (um pacote `controllers/`, outro `services/`...)? Porque
quase toda mudança mexe num assunto só. Para alterar "sessão de treino", tudo está em `sessao/`.
E se um dia um módulo precisar virar um microsserviço, ele já está isolado.

### Regras entre módulos

```mermaid
flowchart LR
    auth --> usuario
    plano --> exercicio
    sessao --> plano
    sessao --> exercicio
    auth & usuario & exercicio & plano & sessao --> shared
```

1. **Um módulo só chama o *service* público de outro**, nunca o repositório ou a entidade dele.
   Exemplo: `SessaoService` chama `PlanoService.buscarDivisao(...)`, mas não usa `PlanoRepository`.
2. **Referências entre módulos são por UUID**, não por relacionamento JPA. `SessaoTreino` guarda
   `divisaoId` (um UUID), e não `@ManyToOne DivisaoTreino`. Assim um módulo não carrega as entidades
   do outro, e as fronteiras ficam claras.
3. **As setas só vão num sentido.** `exercicio` não conhece `plano` nem `sessao`. É por isso que a rota
   `/exercicios/{id}/ultima-execucao` mora no módulo `sessao`: o dado é das sessões.
4. **Para avisar outros módulos sem conhecê-los, publica-se um evento** (`SessaoFinalizadaEvent`, seção 4).

---

## 2. As camadas dentro de cada módulo

```
modulo/
├─ api/             porta de entrada HTTP: @RestController
├─ dto/             objetos de entrada/saída (record)
├─ application/     casos de uso: @Service + @Transactional
├─ domain/          entidades JPA, enums, regras de negócio
└─ infrastructure/  acesso a dados: repositórios Spring Data, consultas
```

| Camada | Responsabilidade | Pode usar | Nunca faz |
|---|---|---|---|
| **api** (controller) | Receber HTTP, validar formato (`@Valid`), pegar o usuário do JWT, escolher status (200/201/204) | `application`, `dto` | Regra de negócio; devolver entidade JPA |
| **dto** | Formato do JSON de entrada e saída | `domain` (enums) | Lógica |
| **application** (service) | Orquestrar um caso de uso: carregar, chamar o domínio, salvar, montar a resposta, abrir/fechar transação | `domain`, `infrastructure`, services de outros módulos | Conhecer HTTP (`HttpServletRequest`, status...) |
| **domain** | Estado e **regras** ("não registrar série em treino finalizado", "repsMax ≥ repsMin") | `shared` (exceções, `EntidadeBase`) | Depender de Spring Web ou de repositório |
| **infrastructure** | Ler e gravar no banco | `domain` | Regra de negócio |

A dependência aponta sempre para dentro: **api → application → domain ← infrastructure**.

> **Onde ficam os DTOs?** Em `auth` e `usuario` estão em `api/dto` (só o controller os usa). Nos
> módulos `exercicio`, `plano` e `sessao` estão em `dto/`, no nível do módulo, porque **outros módulos
> também os usam**. Exemplo: `sessao` recebe `DivisaoResponse` de `PlanoService`. Um DTO dentro de `api`
> passaria a ideia errada de que só o controller depende dele.

### Caminho de uma requisição

Exemplo: `POST /api/v1/sessoes/{id}/series` (registrar uma série).

```mermaid
sequenceDiagram
    participant App
    participant F as Spring Security
    participant C as SessaoController
    participant S as SessaoService
    participant D as SessaoTreino (domínio)
    participant R as SessaoRepository
    participant E as ExercicioService / PlanoService
    App->>F: POST + Authorization: Bearer <jwt>
    F->>F: valida assinatura e validade do JWT
    F->>C: request autenticado
    C->>C: @Valid SerieRequest (400 se inválido)
    C->>S: registrarSerie(usuarioId, sessaoId, request)
    Note over S: @Transactional abre a transação
    S->>R: findByIdAndUsuarioId (404 se não for do usuário)
    S->>E: validarUtilizaveis / buscarDivisao (422 se inválido)
    S->>D: sessao.registrarSerie(...)
    D->>D: regra: treino em andamento? calcula o número da série
    S->>R: flush (INSERT na serie_executada)
    S->>S: monta SessaoResponse (ainda dentro da transação)
    Note over S: commit
    S-->>C: SessaoResponse
    C-->>App: 201 + JSON
```

Se qualquer passo lançar exceção, o `GlobalExceptionHandler` a transforma em JSON de erro (seção 5) e a
transação é desfeita (rollback).

---

## 3. Catálogo de classes

### Raiz

| Classe | O que faz |
|---|---|
| `CadernoDeTreinoApiApplication` | Ponto de entrada (`main`). `@SpringBootApplication` liga a varredura de componentes (acha todo `@Service`, `@RestController`...) e a autoconfiguração. As classes `*Properties` são registradas pelo `@EnableConfigurationProperties` do `SecurityConfig`. |

### `shared` — base comum

| Classe | Camada | O que faz |
|---|---|---|
| `common/EntidadeBase` | domínio | Superclasse das entidades: `id` UUID gerado **na criação do objeto** (ou o id enviado pelo app, via `usarIdDoCliente`), `versao` (`@Version`, optimistic locking) e `criadoEm`/`atualizadoEm` da auditoria JPA. `registrarAlteracao` atualiza a data da raiz quando só os filhos mudam. |
| `common/PaginaResponse<T>` | dto | Envelope de página (`conteudo`, `pagina`, `tamanho`, `totalElementos`, `totalPaginas`). Evita expor o `Page` do Spring, cujo JSON é instável. |
| `config/TempoConfig` | config | Bean `Clock` (UTC) usado em todo lugar no lugar de `Instant.now()`, o que permite congelar o tempo nos testes. Liga a auditoria JPA. |
| `config/CorsProperties` | config | Lê `app.cors.*`: origens que podem chamar a API pelo navegador. |
| `config/OpenApiConfig` | config | Configura o Swagger: título e esquema de segurança "Bearer JWT" (botão Authorize). |
| `config/AgendamentoConfig` | config | `@EnableScheduling`: liga as tarefas `@Scheduled`. |
| `armazenamento/ArmazenamentoDeArquivos` | infra | **Strategy** do storage de arquivos: URL pré-assinada de envio e de download, apagar. |
| `armazenamento/S3Armazenamento`, `ArmazenamentoDesabilitado` | infra | Implementações: S3 / MinIO (AWS SDK v2) ou "desligado" (503) quando não há bucket configurado. |
| `armazenamento/ArmazenamentoConfig`, `ArmazenamentoProperties` | config | Escolhe a implementação conforme `app.armazenamento.*`. |
| `email/EnviadorEmail`, `EnviadorEmailLog` | infra | **Strategy** de e-mail; em dev, o e-mail aparece no log. |
| `security/SecurityConfig` | config | Regras de acesso (o que é público e o que exige token), CORS, API sem sessão (stateless), `PasswordEncoder` (bcrypt), codificador e decodificador de JWT. |
| `security/JwtProperties` | config | Lê `app.jwt.*`: emissor, validade dos tokens e caminho das chaves. |
| `security/RsaKeyProvider` | config | Carrega o par de chaves RSA dos arquivos PEM ou gera um temporário em desenvolvimento. |
| `security/UsuarioLogado` | utilitário | `UsuarioLogado.id(jwt)`: extrai o UUID do usuário do claim `sub`. |
| `exception/RecursoNaoEncontradoException` | erro | → 404 |
| `exception/ConflitoException` | erro | → 409 (e-mail já usado, já existe treino aberto) |
| `exception/RegraNegocioException` | erro | → 422 (pedido bem formado que viola uma regra) |
| `exception/AcessoNegadoException` | erro | → 403 (ex.: editar exercício global) |
| `exception/NaoAutenticadoException` | erro | → 401 (login inválido, refresh token inválido) |
| `exception/ServicoIndisponivelException` | erro | → 503 (ex.: storage de fotos não configurado) |
| `exception/MuitasTentativasException` | erro | → 429 + cabeçalho `Retry-After` (limite de login) |
| `exception/GlobalExceptionHandler` | api | `@RestControllerAdvice`: converte qualquer exceção em **ProblemDetail** (RFC 9457), o formato padrão de erro JSON. |

### `usuario`

| Classe | Camada | O que faz |
|---|---|---|
| `domain/Usuario` | domínio | Entidade: nome, e-mail (sempre minúsculo), hash da senha, unidade de peso, descanso padrão. |
| `domain/UnidadePeso` | domínio | Enum `KG` / `LB`. |
| `domain/UsuarioExcluidoEvent` | domínio | Publicado antes de apagar a conta, para módulos com dados fora do banco (fotos) limparem a parte deles. |
| `infrastructure/UsuarioRepository` | infra | `findByEmail`, `existsByEmail`. |
| `application/UsuarioService` | aplicação | Criar usuário, buscar por id/e-mail, atualizar perfil, `alterarSenha` (recebe o hash) e `excluir` (publica `UsuarioExcluidoEvent`; o banco apaga o resto em cascata). O `AuthService` o usa no cadastro e no login (por isso a seta `auth → usuario`). Diferente dos módulos mais novos, devolve a entidade `Usuario` e o controller converte para DTO. Funciona porque `Usuario` não tem coleções LAZY. |
| `api/UsuarioController` | api | `GET` e `PATCH /usuarios/me`. |
| `api/dto/UsuarioResponse`, `AtualizarUsuarioRequest` | dto | Saída do perfil; entrada do PATCH (campos nulos não são alterados). |

### `auth`

| Classe | Camada | O que faz |
|---|---|---|
| `domain/RefreshToken` | domínio | Guarda o **hash SHA-256** do refresh token, a validade e a data de revogação. O token em si nunca é gravado. |
| `infrastructure/RefreshTokenRepository` | infra | Busca por hash; `revogarTodosDoUsuario` (UPDATE em massa, usado quando detecta roubo). |
| `domain/TokenRedefinicaoSenha`, `infrastructure/TokenRedefinicaoRepository` | domínio / infra | Link de "esqueci a senha": só o hash, válido 30 min, uso único. |
| `application/TokenService` | aplicação | Emite o access token (JWT assinado com RSA, 15 min) e gera o refresh token aleatório (30 dias). |
| `application/TokensEmitidos` | aplicação | Record com o par de tokens emitido. |
| `application/AuthService` | aplicação | Registrar, login, refresh **com rotação** (cada uso troca o token; reusar um antigo revoga todos) e logout. O login passa pelo `LimitadorDeTentativas`. |
| `application/LimitadorDeTentativas` | aplicação | 5 erros em 15 min por e-mail + IP → 429. Janela deslizante em memória (vale para uma instância). |
| `application/ContaService` | aplicação | Esqueci a senha (sempre 202), redefinir senha, trocar senha (ambos derrubam as sessões) e excluir conta (pede a senha). |
| `api/ContaController` | api | `/auth/esqueci-senha`, `/auth/redefinir-senha`, `PUT /usuarios/me/senha`, `DELETE /usuarios/me`. |
| `api/AuthController` | api | `POST /auth/registrar`, `/login`, `/refresh`, `/logout` (rotas públicas). |
| `api/dto/*` | dto | `RegistrarRequest`, `LoginRequest`, `RefreshRequest`, `TokenResponse`, `EsqueciSenhaRequest`, `RedefinirSenhaRequest`, `AlterarSenhaRequest`, `ExcluirContaRequest`. |

### `exercicio`

| Classe | Camada | O que faz |
|---|---|---|
| `domain/Exercicio` | domínio | Entidade. `usuarioId == null` → exercício **global** (do catálogo); preenchido → personalizado. Regras: ao menos um grupo muscular principal, sem grupo repetido. `desativar()` faz exclusão lógica. |
| `domain/GrupoMuscularAlvo` | domínio | **Objeto de valor** (`@Embeddable`): grupo muscular + se é principal. Fica na tabela `exercicio_grupo_muscular`. |
| `domain/GrupoMuscular`, `Equipamento`, `TipoExercicio` | domínio | Enums (PEITO, COSTAS...; BARRA, HALTER...; COMPOSTO/ISOLADO). |
| `infrastructure/ExercicioRepository` | infra | CRUD + consultas de nome duplicado. Estende `JpaSpecificationExecutor` para buscas dinâmicas. |
| `infrastructure/ExercicioSpecs` | infra | Monta o `WHERE` da busca conforme os filtros preenchidos (grupo, equipamento, texto, só personalizados). |
| `application/ExercicioService` | aplicação | Listar (paginado), buscar, criar, editar, desativar. **API pública para outros módulos:** `validarUtilizaveis(...)` e `resumos(...)` (nomes por id). |
| `api/ExercicioController` | api | `/exercicios` (GET com filtros, POST), `/exercicios/{id}` (GET, PUT, DELETE). |
| `dto/*` | dto | `ExercicioRequest`, `GrupoMuscularRequest`, `ExercicioFiltro`, `ExercicioResponse`, `ExercicioResumo`. |

### `plano`

| Classe | Camada | O que faz |
|---|---|---|
| `domain/PlanoTreino` | domínio | **Raiz do agregado**: nome, objetivo, datas, ativo. Contém as divisões (`cascade = ALL`, `orphanRemoval`). |
| `domain/DivisaoTreino` | domínio | "Treino A", "Treino B"...: ordem, dias da semana e lista de exercícios prescritos. |
| `domain/ExercicioPrescrito` | domínio | Uma linha do plano: exercício, séries, faixa de reps, carga, descanso, RIR alvo, método, incremento de carga. |
| `domain/Prescricao` | domínio | Record com os dados de uma prescrição, passados ao domínio de uma vez (`aplicar(ordem, prescricao)`). |
| `domain/DiasSemanaConverter` | domínio | `AttributeConverter`: converte `Set<DayOfWeek>` ⇄ texto `"1,3,5"` na coluna. |
| `domain/ObjetivoTreino`, `MetodoTreino` | domínio | Enums (HIPERTROFIA, FORCA...; NORMAL, DROP_SET...). |
| `domain/PlanoExcluidoEvent` | domínio | Publicado ao excluir um plano (vira lápide no módulo `sincronizacao`). |
| `infrastructure/PlanoRepository` | infra | Busca por usuário, plano ativo, `desativarOutros` (UPDATE em massa) e `buscarDivisao` (JPQL). |
| `application/PlanoService` | aplicação | Criar, editar (**mescla por id** para não quebrar o histórico), excluir, ativar. **API pública:** `buscarPlanoAtivo`, `buscarDivisao`. |
| `api/PlanoController` | api | `/planos`, `/planos/ativo`, `/planos/{id}`, `/planos/{id}/ativar`. |
| `dto/*` | dto | `PlanoRequest` → `DivisaoRequest` → `PrescricaoRequest` (entrada aninhada); `PlanoResponse`, `PlanoResumoResponse`, `DivisaoResponse`, `PrescricaoResponse`. |

### `sessao`

| Classe | Camada | O que faz |
|---|---|---|
| `domain/SessaoTreino` | domínio | **Raiz do agregado**: um treino realizado. Regras: só registra série em treino aberto, numera as séries por exercício, só finaliza com ao menos uma série, calcula volume e duração. |
| `domain/SerieExecutada` | domínio | Uma série feita: reps, carga, RIR, descanso, tipo. `corrigir()` e `volumeKg()`. |
| `domain/TipoSerie` | domínio | Enum AQUECIMENTO / TRABALHO / DROP / FALHA (aquecimento não conta volume). |
| `domain/SessaoFinalizadaEvent` | domínio | Evento publicado ao finalizar um treino (seção 4). |
| `domain/SessaoExcluidaEvent` | domínio | Publicado ao descartar um treino (vira lápide no `sincronizacao`). |
| `infrastructure/SessaoRepository` | infra | Treino aberto, histórico por período, último treino entre certas divisões. |
| `infrastructure/SerieRepository` | infra | Última sessão em que um exercício foi feito; séries de um exercício numa sessão. |
| `application/SessaoService` | aplicação | Iniciar, registrar/corrigir/remover série, finalizar, excluir, histórico, última execução. Operações **idempotentes** pelo id do app e horários do cliente (tolerância de 5 min no futuro). API pública usada por progressao, estatistica, notificacao e sync. |
| `api/SessaoController` | api | `/sessoes` e sub-rotas (séries, finalizar, em andamento, histórico). |
| `api/UltimaExecucaoController` | api | `GET /exercicios/{id}/ultima-execucao`. |
| `dto/*` | dto | `IniciarSessaoRequest`, `SerieRequest`, `CorrecaoSerieRequest`, `FinalizarSessaoRequest`, `SessaoResponse`, `SessaoResumoResponse`, `SerieResponse`, `UltimaExecucaoResponse`. |


### `sincronizacao` — app offline

| Classe | Camada | O que faz |
|---|---|---|
| `domain/RegistroExcluido`, `TipoRegistro` | domínio | "Lápide" de um plano ou treino apagado (mesmo id do registro original), para o celular saber que deve apagar também. |
| `infrastructure/RegistroExcluidoRepository` | infra | Lápides de um usuário a partir de um instante. |
| `application/RegistroDeExclusoes` | aplicação | `@EventListener` de `PlanoExcluidoEvent` e `SessaoExcluidaEvent`: grava a lápide **na mesma transação** da exclusão (ou as duas coisas acontecem, ou nenhuma). |
| `application/SincronizacaoService` | aplicação | Junta o que mudou em exercícios, planos e treinos (`alteradosDesde` de cada módulo) + lápides. Devolve `proximoDesde` = agora − 1 min de margem. |
| `api/SincronizacaoController` | api | `GET /sync?desde=` (sem `desde` = carga inicial). |
| `dto/SincronizacaoResponse`, `ExclusaoResponse` | dto | Pacote de mudanças. |

### `progressao` — treino do dia e sugestão de carga

| Classe | Camada | O que faz |
|---|---|---|
| `domain/CalculadoraProgressao` | domínio | **Função pura** da progressão dupla: bateu o topo da faixa em todas as séries → sobe a carga; ficou abaixo do mínimo duas vezes seguidas → reduz; senão mantém e mira +1 rep. |
| `domain/ConselheiroDeload` | domínio | Função pura: recomenda deload após N semanas sem deload ou com 3+ exercícios estagnados. |
| `domain/SugestaoCarga` | domínio | Entidade: a carga e as reps sugeridas para a próxima vez de cada exercício prescrito. |
| `domain/MetaPrescrita`, `SerieRealizada`, `Recomendacao`, `AcaoProgressao` | domínio | Objetos de valor de entrada/saída da calculadora. |
| `application/SeletorDeDivisao` | domínio puro | Regra "qual treino hoje" (agenda → rodízio → primeira; ou a escolhida pelo usuário). Veio do módulo `sessao`. |
| `application/ProgressaoService` | aplicação | Ouve `SessaoFinalizadaEvent` (**AFTER_COMMIT + REQUIRES_NEW**) e recalcula as sugestões; monta as sugestões do treino do dia; avalia deload. |
| `application/TreinoDoDiaService` | aplicação | Plano ativo + divisão sugerida + cargas sugeridas + aviso de deload. |
| `api/TreinoDoDiaController` | api | `GET /treino-do-dia?data=&fuso=&divisaoId=`. |
| `infrastructure/SugestaoCargaRepository`, `dto/*` | infra / dto | `SugestaoCargaResponse`, `TreinoDoDiaResponse`. |

### `estatistica` — recordes e gráficos

| Classe | Camada | O que faz |
|---|---|---|
| `domain/CalculadoraRecordes` | domínio | Função pura: 1RM estimado (Epley, só até 12 reps), maior carga, mais reps, maior volume por série; compara com as melhores marcas. |
| `domain/RecordePessoal`, `TipoRecorde`, `SerieAvaliada`, `NovoRecorde` | domínio | Entidade do recorde e objetos de valor. |
| `infrastructure/RecordeRepository`, `MelhorMarca` | infra | Melhor marca por exercício e tipo, com `select new MelhorMarca(...) ... group by` (projeção em record). |
| `application/EstatisticaService` | aplicação | Ouve `SessaoFinalizadaEvent` e grava recordes; volume semanal por grupo muscular; evolução de um exercício; frequência. |
| `api/EstatisticaController` | api | `/estatisticas/recordes`, `/recordes/sessao/{id}`, `/volume-semanal`, `/exercicios/{id}/evolucao`, `/frequencia`. |

### `corpo` — medidas e fotos

| Classe | Camada | O que faz |
|---|---|---|
| `domain/MedidaCorporal`, `Medidas` | domínio | Peso, % de gordura e circunferências de um dia (uma por data). `Medidas` é o objeto de valor com os números. |
| `domain/FotoProgresso`, `AnguloFoto` | domínio | Metadados da foto (data, ângulo, tipo). O arquivo fica no storage, na chave `usuarios/{id}/fotos/{fotoId}.jpg`. |
| `infrastructure/MedidaRepository`, `FotoRepository` | infra | Consultas por usuário e período. |
| `application/CorpoService` | aplicação | Medidas (upsert por data), URL pré-assinada para **o app enviar a foto direto ao storage**, listagem com URLs temporárias de exibição; ouve `UsuarioExcluidoEvent` e apaga os arquivos **depois do commit**. |
| `api/CorpoController`, `dto/*` | api / dto | `/medidas` e `/medidas/fotos`. |

### `notificacao` — push e lembretes

| Classe | Camada | O que faz |
|---|---|---|
| `domain/DispositivoPush`, `Plataforma` | domínio | Token de push de um aparelho (ANDROID, IOS, WEB). Upsert pelo token. |
| `domain/Lembrete` | domínio | "Toda segunda às 18:30 (America/Sao_Paulo)". `deveDispararEm(agora)` compara **no fuso do usuário** e evita envio duplicado. |
| `domain/PreferenciaNotificacao` | domínio | Aviso de inatividade (liga/desliga, quantos dias). Chave = `usuario_id`; sem linha = valores padrão. Avisa uma vez por período parado. |
| `infrastructure/EnviadorPush` + `EnviadorPushLog` | infra | **Strategy**: hoje só escreve no log; uma implementação FCM entra no lugar sem mudar o service. |
| `application/NotificacaoService` | aplicação | CRUD de dispositivos, lembretes e preferências; `dispararLembretes()` e `avisarInatividade()`. |
| `application/AgendadorNotificacoes` | aplicação | `@Scheduled`: lembretes a cada minuto, inatividade 1×/dia. Desliga com `app.notificacao.agendador-habilitado=false`. |
| `api/NotificacaoController`, `dto/*` | api / dto | `/notificacoes/dispositivos`, `/lembretes`, `/preferencias`. |

---

## 4. Padrões de projeto usados

### Visão rápida

| Padrão | Tipo | Onde | Para quê |
|---|---|---|---|
| Monólito modular | Arquitetura | pacotes por módulo | Organizar por assunto do negócio, com fronteiras claras |
| Arquitetura em camadas | Arquitetura | `api` / `application` / `domain` / `infrastructure` | Separar HTTP, casos de uso, regras e banco |
| Injeção de dependência (IoC) | Estrutural | todo o projeto (`@RequiredArgsConstructor`) | O Spring cria e entrega as dependências; facilita testes |
| Service Layer | Arquitetura | `*Service` | Um método = um caso de uso, com a transação |
| Repository | DDD / acesso a dados | `*Repository` | Acesso ao banco como se fosse uma coleção |
| DTO | Estrutural | `dto/*` (records) | Separar o contrato JSON da entidade do banco |
| Agregado e raiz de agregado | DDD | `PlanoTreino`, `SessaoTreino` | Um ponto único que garante as regras do conjunto |
| Modelo de domínio rico | DDD | métodos nas entidades | As regras moram junto dos dados |
| Objeto de valor | DDD | `GrupoMuscularAlvo`, `Prescricao`, records | Valor imutável, sem identidade própria |
| Factory Method | Criacional | `Exercicio.personalizado(...)`, `SessaoTreino.iniciar(...)` | Criação com nome claro e já válida |
| Builder | Criacional | `JwtClaimsSet.builder()` em `TokenService` | Montar um objeto com muitos campos opcionais |
| Specification | Comportamental | `ExercicioSpecs` | Combinar filtros dinâmicos no `WHERE` |
| Strategy | Comportamental | `PasswordEncoder` delegante; `Clock`; `ArmazenamentoDeArquivos`, `EnviadorPush`, `EnviadorEmail` | Trocar o algoritmo sem mudar quem usa |
| Observer / Evento de domínio | Comportamental | `SessaoFinalizadaEvent`, `PlanoExcluidoEvent`, `SessaoExcluidaEvent`, `UsuarioExcluidoEvent` | Avisar outros módulos sem acoplamento |
| Adapter | Estrutural | `DiasSemanaConverter` | Adaptar o tipo Java ao tipo da coluna |
| Facade | Estrutural | API pública dos services (`resumos`, `buscarDivisao`) | Um módulo expõe uma porta simples e esconde o resto |
| Proxy (AOP) | Estrutural | `@Transactional` | O Spring envolve o service para abrir e fechar a transação |
| Template Method | Comportamental | `EntidadeBase` (`@MappedSuperclass`) | Comportamento comum herdado por todas as entidades |
| Null Object | Comportamental | `FinalizarSessaoRequest.VAZIO` | Evitar `if (request == null)` espalhado |
| Tratamento centralizado de erros | Spring | `GlobalExceptionHandler` | Todas as exceções viram o mesmo formato JSON |
| Soft delete | Persistência | `Exercicio.desativar()` | Não apagar o que o histórico ainda referencia |
| Tombstone (lápide) | Persistência | `RegistroExcluido` | Avisar o app offline do que foi apagado |
| Optimistic locking | Persistência | `@Version` na `EntidadeBase` | Detectar duas edições simultâneas sem travar o banco |
| Idempotência | Integração | ids gerados pelo app (`POST` repetido não duplica) | Reenvio seguro da fila offline |
| Rate limiting | Segurança | `LimitadorDeTentativas` | Frear força bruta no login |
| Scheduler | Integração | `AgendadorNotificacoes` (`@Scheduled`) | Tarefas periódicas |
| Função pura / núcleo funcional | Design | `SeletorDeDivisao`, `CalculadoraProgressao`, `CalculadoraRecordes`, `ConselheiroDeload` | Regra isolada, testável sem Spring |

### Os mais importantes, explicados

#### Service Layer + Repository + DTO: o trio de toda requisição

```java
// Controller: só HTTP
@PostMapping("/{id}/finalizar")
public SessaoResponse finalizar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, ...) {
    return service.finalizar(UsuarioLogado.id(jwt), id, request);
}

// Service: orquestra o caso de uso dentro de uma transação
@Transactional
public SessaoResponse finalizar(UUID usuarioId, UUID sessaoId, FinalizarSessaoRequest request) {
    SessaoTreino sessao = carregar(usuarioId, sessaoId);        // Repository
    sessao.finalizar(clock.instant(), request.rpeSessao(), ...); // regra no domínio
    eventos.publishEvent(new SessaoFinalizadaEvent(...));       // Observer
    return paraResponse(sessao);                                // entidade → DTO
}
```

Repare que o service **não tem `if` de regra de negócio**: a pergunta "pode finalizar?" é respondida
pela própria `SessaoTreino`. O service só coordena.

**Por que nunca devolver a entidade direto no controller?**
- O JSON mudaria sempre que a tabela mudasse.
- Campos internos vazariam, como `senhaHash` no `Usuario`.
- Com `spring.jpa.open-in-view=false`, ler uma coleção LAZY fora da transação dá
  `LazyInitializationException`. Por isso o DTO é montado **dentro** do service.

#### Agregado (DDD): `PlanoTreino` e `SessaoTreino`

Um **agregado** é um grupo de objetos que muda junto e tem uma **raiz** por onde tudo passa:

```
SessaoTreino (raiz)            PlanoTreino (raiz)
 └─ SerieExecutada *            └─ DivisaoTreino *
                                    └─ ExercicioPrescrito *
```

- Não existe `SerieService` nem endpoint que salve uma série sozinha: tudo passa por
  `sessao.registrarSerie(...)`, `sessao.serie(id).corrigir(...)` e `sessao.removerSerie(id)`.
- Como a raiz vê o conjunto inteiro, ela consegue garantir regras do conjunto ("número da série =
  maior número deste exercício + 1").
- `getSeries()` devolve uma lista **não modificável**: ninguém de fora consegue fazer `series.add(...)`
  e pular as regras.
- Salvar a raiz salva os filhos (`cascade = ALL`); tirar um filho da lista apaga a linha
  (`orphanRemoval = true`).

#### Modelo de domínio rico × anêmico

Num modelo **anêmico**, a entidade só tem getters e setters e as regras ficam espalhadas pelos services.
Aqui as entidades **não têm setters públicos**; elas expõem **intenções**:

| Em vez de... | Usa-se |
|---|---|
| `sessao.setFim(agora)` | `sessao.finalizar(agora, rpe, obs)`, que valida antes |
| `exercicio.setAtivo(false)` | `exercicio.desativar()` |
| `plano.setAtivo(true)` | `plano.ativar()` |

O construtor sem argumentos é `protected` (o JPA precisa dele, o resto do código não usa).

#### Factory Method

```java
SessaoTreino.iniciar(usuarioId, divisaoId, nome, deload, agora);
Exercicio.personalizado(usuarioId, nome, equipamento, tipo, instrucoes, grupos);
```

O nome do método diz a intenção (`iniciar` e não `new`) e o objeto já nasce válido.
`Exercicio.personalizado` exige `usuarioId`: exercícios globais só entram pela migration do catálogo.

#### Specification: filtros dinâmicos

A busca de exercícios tem 4 filtros opcionais. Sem Specification seriam 16 métodos de repositório
(todas as combinações). Com ela, cada filtro preenchido acrescenta um pedaço ao `WHERE`:

```java
repository.findAll(ExercicioSpecs.busca(usuarioId, grupo, equipamento, texto, somentePersonalizados), pageable);
```

#### Observer / Evento de domínio

```java
eventos.publishEvent(new SessaoFinalizadaEvent(...));   // SessaoService publica
```

Quem publica não sabe quem escuta. O módulo `progressao` (e também o `estatistica`) só declara:

```java
@TransactionalEventListener(phase = AFTER_COMMIT)
@Transactional(propagation = REQUIRES_NEW)   // a transação original já terminou: precisa de uma nova
void aoFinalizarSessao(SessaoFinalizadaEvent e) { /* calcular a próxima carga */ }
```

O módulo `sessao` não muda nada. `AFTER_COMMIT` garante que só reage se o treino foi mesmo gravado. Se o
cálculo falhar, é registrado no log e o treino continua salvo.

Já as exclusões usam `@EventListener` **síncrono**: `PlanoExcluidoEvent` grava a lápide e
`UsuarioExcluidoEvent` coleta as fotos a apagar **dentro da mesma transação** — se algo falhar, tudo
volta atrás junto.

#### Strategy

- **`PasswordEncoder`**: `PasswordEncoderFactories.createDelegatingPasswordEncoder()` grava o hash com
  prefixo (`{bcrypt}$2a$...`). Se um dia trocar o algoritmo para argon2, as senhas antigas continuam
  funcionando: o prefixo diz qual estratégia usar em cada uma.
- **`Clock`**: em produção é `Clock.systemUTC()`; num teste, pode ser `Clock.fixed(...)`. O código
  que usa `clock.instant()` não percebe a diferença.
- **`ArmazenamentoDeArquivos`, `EnviadorPush`, `EnviadorEmail`**: interfaces com uma implementação de
  desenvolvimento (desligado / log). Para produção basta registrar outra implementação (S3 já existe;
  FCM e SMTP são o próximo passo) sem tocar nos services.
#### Adapter: `DiasSemanaConverter`

O Java trabalha com `Set<DayOfWeek>`; a coluna guarda o texto `"1,3,5"`. O `AttributeConverter` traduz
nos dois sentidos, e nenhuma outra classe precisa saber do formato do banco.

#### Facade: a "porta" de cada módulo

`ExercicioService.resumos(ids)` e `PlanoService.buscarDivisao(...)` são métodos pensados para **outros
módulos**. Por trás eles usam repositório, entidades e conversões, mas quem chama só vê um método
simples que devolve DTO. Se a implementação interna mudar, os outros módulos nem ficam sabendo.

#### Proxy: como o `@Transactional` funciona

O Spring não injeta o `SessaoService` "puro" no controller: injeta um **proxy** (uma subclasse gerada)
que faz:

```
abrir transação → chamar o método real → commit (ou rollback se lançar exceção)
```

Consequência prática: **chamar um método `@Transactional` de dentro da mesma classe não passa pelo
proxy**, e a anotação desse método interno é ignorada.

#### Função pura: `SeletorDeDivisao`

A regra "qual treino hoje?" recebe dados prontos (divisões, dia da semana, última divisão feita) e
devolve a escolha. Não acessa banco nem relógio. Por isso o `SeletorDeDivisaoTest` testa 6 cenários
sem subir o Spring, em milissegundos. Essa é a ideia de **separar a decisão (pura) da coleta de dados
(service)**.

---

## 5. Convenções do projeto

### Exceção → status HTTP

| Exceção | Status | Quando |
|---|---|---|
| `MethodArgumentNotValidException` (`@Valid`) | 400 | JSON com campo faltando ou fora do limite |
| `NaoAutenticadoException` | 401 | Login ou refresh inválido |
| `AcessoNegadoException` | 403 | Tentar editar um exercício global |
| `RecursoNaoEncontradoException` | 404 | Não existe, **ou é de outro usuário** (não revelamos que existe) |
| `ConflitoException` | 409 | E-mail já cadastrado, treino já aberto |
| `RegraNegocioException` | 422 | Regra violada: finalizar sem séries, prescrição de outra divisão... |
| `ObjectOptimisticLockingFailureException` | 409 | Duas edições do mesmo registro ao mesmo tempo (`versao` mudou) |
| `MuitasTentativasException` | 429 | Muitos logins errados (com `Retry-After`) |
| `ServicoIndisponivelException` | 503 | Storage de fotos não configurado |

Todas viram JSON no formato **ProblemDetail**:

```json
{ "type": "about:blank", "title": "Regra de negócio violada", "status": 422,
  "detail": "Registre ao menos uma série antes de finalizar, ou descarte o treino." }
```

### Segurança dos dados por usuário

Toda busca usa **id + usuarioId** (`findByIdAndUsuarioId`). O usuário vem do JWT, nunca do corpo da
requisição. Assim não há como acessar o treino de outra pessoa trocando o id na URL.

### Nomes

| Sufixo | Significa |
|---|---|
| `*Controller` | Recebe HTTP |
| `*Service` | Casos de uso |
| `*Repository` | Acesso ao banco |
| `*Request` / `*Response` | DTO de entrada / saída |
| `*Resumo*` | Versão enxuta de um DTO (listas) |
| `*Event` | Evento de domínio |
| `*Properties` | Configuração lida do `application.properties` |
| `*Specs` | Specifications (filtros dinâmicos) |

### Transações

- Métodos que só leem: `@Transactional(readOnly = true)` (o Hibernate pula a verificação de mudanças).
- Métodos que alteram: `@Transactional`. Não é preciso chamar `save()` numa entidade já carregada: o
  Hibernate detecta a mudança e grava no commit (*dirty checking*).
- `saveAndFlush`/`flush()` aparece quando a resposta precisa dos ids já gerados.

---

## 6. Receita: criar um módulo novo

Exemplo: `corpo` (peso e medidas).

1. **Migration** `V6__corpo.sql` em `db/migration` (copie a seção do `database/schema.sql`; use
   `INTEGER` e `VARCHAR`, que o `ddl-auto=validate` compara com o Java).
2. **domain**: `MedidaCorporal extends EntidadeBase`, com construtor `protected` vazio, método fábrica e
   métodos de intenção.
3. **infrastructure**: `MedidaRepository extends JpaRepository<MedidaCorporal, UUID>` com
   `findByIdAndUsuarioId`.
4. **dto**: `MedidaRequest` (com Bean Validation) e `MedidaResponse` (records).
5. **application**: `MedidaService` com `@Service`, `@RequiredArgsConstructor`, `@Transactional`; monta
   os DTOs dentro da transação.
6. **api**: `MedidaController` com `@Tag`/`@Operation` para o Swagger e `UsuarioLogado.id(jwt)`.
7. **Testes**: primeiro as regras do domínio (rápidos, sem Spring); depois o controller com `@WebMvcTest`.
8. Precisa de dados de outro módulo? Chame o **service público** dele, nunca o repositório.
