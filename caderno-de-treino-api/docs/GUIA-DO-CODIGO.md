# Guia do código — passeio pelo que já existe

Este guia explica, arquivo por arquivo, o código dos módulos `shared`, `usuario` e `auth`, e segue
requisições reais de ponta a ponta. A ideia é ler com o código aberto ao lado.

> Os módulos `exercicio`, `plano` e `sessao`, o mapa de todas as classes e os padrões de projeto
> estão em [CLASSES-E-PADROES.md](CLASSES-E-PADROES.md).

**Sumário**

1. [Mapa dos arquivos](#1-mapa-dos-arquivos)
2. [Conceitos que aparecem em todo lugar](#2-conceitos-que-aparecem-em-todo-lugar)
3. [O que acontece quando a API sobe](#3-o-que-acontece-quando-a-api-sobe)
4. [Módulo `shared`](#4-módulo-shared)
5. [Módulo `usuario`](#5-módulo-usuario)
6. [Módulo `auth`](#6-módulo-auth)
7. [Requisições de ponta a ponta](#7-requisições-de-ponta-a-ponta)
8. [Banco: a migration V1](#8-banco-a-migration-v1)
9. [Testes](#9-testes)
10. [Exercícios para fixar](#10-exercícios-para-fixar)

---

## 1. Mapa dos arquivos

```
src/main/java/br/com/cadernodetreino/api/
├─ CadernoDeTreinoApiApplication.java      ponto de entrada (gerado pelo Spring Initializr)
│
├─ shared/                                 coisas usadas por todos os módulos
│  ├─ common/EntidadeBase.java             id + datas de auditoria de toda entidade
│  ├─ config/TempoConfig.java              relógio da aplicação + auditoria JPA
│  ├─ config/CorsProperties.java           lê app.cors.* do application.properties
│  ├─ exception/                           exceções de negócio + tradutor para HTTP
│  │  ├─ RecursoNaoEncontradoException.java   → 404
│  │  ├─ ConflitoException.java               → 409
│  │  ├─ NaoAutenticadoException.java         → 401
│  │  └─ GlobalExceptionHandler.java          converte exceções em JSON (ProblemDetail)
│  └─ security/
│     ├─ JwtProperties.java                lê app.jwt.*
│     ├─ RsaKeyProvider.java               carrega/gera as chaves RSA
│     ├─ SecurityConfig.java               regras de segurança, encoder/decoder de JWT
│     └─ UsuarioLogado.java                pega o id do usuário de dentro do JWT
│
├─ usuario/
│  ├─ domain/Usuario.java, UnidadePeso.java
│  ├─ infrastructure/UsuarioRepository.java
│  ├─ application/UsuarioService.java
│  └─ api/UsuarioController.java, dto/UsuarioResponse.java, dto/AtualizarUsuarioRequest.java
│
└─ auth/
   ├─ domain/RefreshToken.java
   ├─ infrastructure/RefreshTokenRepository.java
   ├─ application/AuthService.java, TokenService.java, TokensEmitidos.java
   └─ api/AuthController.java, dto/(Registrar|Login|Refresh)Request.java, dto/TokenResponse.java

src/main/resources/
├─ application.properties                  configuração geral (comentada)
├─ application-local.properties            perfil "local" (sem Docker)
└─ db/migration/V1__usuario_e_auth.sql     cria as tabelas usuario e refresh_token
```

Cada módulo segue as quatro camadas descritas em [ARQUITETURA.md](ARQUITETURA.md#3-camadas-dentro-de-cada-módulo):
`api` → `application` → `domain` ← `infrastructure`.

---

## 2. Conceitos que aparecem em todo lugar

### Bean e injeção de dependência
O Spring cria os objetos da aplicação (os **beans**) e entrega a cada um as dependências de que ele precisa.
Uma classe vira bean quando tem `@Component` ou uma especialização dele:

| Anotação | Usada em | Significado extra |
|---|---|---|
| `@Component` | `RsaKeyProvider` | bean genérico |
| `@Service` | `UsuarioService`, `AuthService` | regra de negócio |
| `@RestController` | `AuthController` | recebe HTTP e devolve JSON |
| `@Configuration` + `@Bean` | `SecurityConfig` | métodos que *fabricam* beans (útil para classes de bibliotecas, que não dá para anotar) |

Interfaces que estendem `JpaRepository` também viram beans: o Spring Data gera a implementação delas.

A injeção é feita **pelo construtor**:

```java
@Service
@RequiredArgsConstructor          // Lombok gera um construtor com todos os campos final
public class UsuarioService {
    private final UsuarioRepository repository;   // o Spring passa o bean no construtor
}
```

Por que pelo construtor e não com `@Autowired` no campo? Os campos podem ser `final`, a classe não
existe "pela metade" e, nos testes, basta chamar `new UsuarioService(mockDoRepositorio)`.

### Lombok
Lombok gera código repetitivo em tempo de compilação:

| Anotação | Gera |
|---|---|
| `@Getter` | métodos `getX()` |
| `@RequiredArgsConstructor` | construtor com os campos `final` |
| `@NoArgsConstructor(access = PROTECTED)` | construtor vazio `protected` (exigido pelo JPA) |

### `record`
Um `record` (Java 16+) é uma classe imutável só de dados:

```java
public record LoginRequest(String email, String senha) {}
```

Isso já gera construtor, `email()`, `senha()`, `equals`, `hashCode` e `toString`. Usamos records em
todos os DTOs e nas classes de propriedades.

### `@Transactional`
Abre uma transação de banco no início do método e faz *commit* no fim. Se sair uma `RuntimeException`,
faz *rollback*: tudo o que foi feito no método é desfeito. Quando um método transacional chama outro, o
segundo **entra na mesma transação** (comportamento padrão, chamado `REQUIRED`).

---

## 3. O que acontece quando a API sobe

Quando você roda `.\mvnw.cmd spring-boot:run`:

1. **`main`** em `CadernoDeTreinoApiApplication` chama `SpringApplication.run(...)`.
2. **`@SpringBootApplication`** faz duas coisas:
   - escaneia o pacote `br.com.cadernodetreino.api` e os subpacotes atrás de `@Component`,
     `@Service`, `@Configuration` etc.;
   - liga a **autoconfiguração**: como `spring-boot-starter-webmvc` está no `pom.xml`, sobe um Tomcat;
     como `flyway` está lá, configura o Flyway; e assim por diante.
3. **Lê a configuração:** `application.properties`, depois o perfil ativo (`application-local.properties`)
   e depois `./config/application-local.properties`. Cada um sobrescreve o anterior.
4. **Docker Compose:** sem o perfil `local`, sobe o `compose.yaml` e configura a conexão com o banco.
5. **Cria os beans de segurança:**
   - `RsaKeyProvider` carrega as chaves, ou gera um par novo e avisa no log;
   - `SecurityConfig` monta o `JwtEncoder`, o `JwtDecoder`, o `PasswordEncoder` e a cadeia de filtros.
6. **Flyway** conecta no banco e roda as migrations pendentes (`V1__...`).
7. **Hibernate** sobe *depois* do Flyway e, com `ddl-auto=validate`, confere se `Usuario` e `RefreshToken`
   batem com as tabelas. Se não baterem, a aplicação para aqui, com a explicação no log.
8. **Tomcat** começa a escutar na porta 8080.

> Foi exatamente esta ordem que apareceu no log quando testamos o perfil `local` sem senha: o erro veio
> no passo 6, com `Failed to initialize dependency 'flywayInitializer' of ... 'entityManagerFactory'`.

---

## 4. Módulo `shared`

### `common/EntidadeBase.java`
Superclasse de todas as entidades: o id e as datas ficam num lugar só.

```java
@MappedSuperclass                                   // não é tabela; os campos vão para a tabela das filhas
@EntityListeners(AuditingEntityListener.class)      // preenche @CreatedDate/@LastModifiedDate
public abstract class EntidadeBase {
    @Id @GeneratedValue(strategy = GenerationType.UUID)  // Hibernate gera o UUID antes do INSERT
    private UUID id;
    @CreatedDate  @Column(updatable = false) private Instant criadoEm;
    @LastModifiedDate                         private Instant atualizadoEm;
}
```

- **UUID e não número sequencial:** o app vai criar registros offline. Com UUID, o celular gera o id
  sozinho, sem consultar o banco e sem risco de colisão. Bônus: ids não sequenciais não revelam quantos
  usuários existem.
- **`Instant`:** é um ponto exato no tempo, sempre em UTC. No banco vira `TIMESTAMPTZ`. O fuso só
  importa na hora de exibir, e isso é papel do web/app.
- **Não há setters:** ninguém consegue mudar o id ou as datas por engano.

### `config/TempoConfig.java`
```java
@EnableJpaAuditing(dateTimeProviderRef = "auditoriaDateTimeProvider")  // liga o preenchimento das datas
@Bean Clock clock() { return Clock.systemUTC(); }
@Bean DateTimeProvider auditoriaDateTimeProvider(Clock clock) { return () -> Optional.of(clock.instant()); }
```
- **Por que um bean `Clock`, em vez de chamar `Instant.now()`?** Para os testes. No `AuthServiceTest`
  usamos `Clock.fixed(2026-12-01T10:00Z)`: assim dá para testar "o token expira em exatamente 30 dias"
  sem depender do horário em que o teste roda.
- **Por que `@EnableJpaAuditing` aqui e não na classe `main`?** Testes de fatia (`@WebMvcTest`) leem as
  anotações da classe `main`. Se ela estivesse lá, esses testes tentariam ligar o JPA, que não existe
  neles, e quebrariam.

### `config/CorsProperties.java` e `security/JwtProperties.java`
```java
@ConfigurationProperties("app.jwt")
public record JwtProperties(String issuer, Duration accessTokenTtl, Duration refreshTokenTtl, ...) {
    public JwtProperties {                                  // "compact constructor" do record
        if (accessTokenTtl == null) accessTokenTtl = Duration.ofMinutes(15);   // valor padrão
    }
}
```
- O Spring liga cada propriedade ao campo de mesmo nome: `app.jwt.access-token-ttl` (kebab-case) vira
  `accessTokenTtl` (camelCase). O texto `15m` é convertido em `Duration` automaticamente.
- **Vantagem sobre `@Value("${app.jwt.issuer}")` espalhado pelo código:** fica tudo tipado num lugar,
  com valores padrão, e um erro de digitação aparece na inicialização.
- Elas são registradas por `@EnableConfigurationProperties` no `SecurityConfig`.

### `security/RsaKeyProvider.java`
Fornece o par de chaves RSA:

| Chave | Fica com | Serve para |
|---|---|---|
| **Privada** | só com a API | **assinar** o JWT |
| **Pública** | pode ser distribuída | **verificar** a assinatura |

Se alguém alterar o token (trocar o id do usuário, por exemplo), a assinatura deixa de bater e o token é
rejeitado.

- **Com `app.jwt.public-key-location` e `private-key-location` preenchidos**, lê os arquivos PEM. A
  função `lerPem` tira as linhas `-----BEGIN ...-----` e decodifica o Base64. Depois, o `KeyFactory`
  monta as chaves: `X509EncodedKeySpec` para a pública e `PKCS8EncodedKeySpec` para a privada.
- **Sem eles**, gera um par de 2048 bits e registra um `log.warn`. Como o par muda a cada start, os
  tokens antigos deixam de valer.
- **Por que RSA (assimétrico) e não um segredo compartilhado (HMAC)?** Com RSA, um serviço que só precisa
  *verificar* tokens recebe apenas a chave pública e não consegue emitir tokens falsos.

### `security/SecurityConfig.java`
O coração da segurança. Cada trecho:

```java
http
  .csrf(AbstractHttpConfigurer::disable)
```
CSRF é um ataque que se aproveita de **cookies** que o navegador envia sozinho. Aqui o token vai no
header `Authorization`, que o navegador não envia automaticamente; então a proteção contra CSRF não se
aplica.

```java
  .cors(Customizer.withDefaults())
```
Usa o bean `CorsConfigurationSource` definido mais abaixo.

```java
  .sessionManagement(s -> s.sessionCreationPolicy(STATELESS))
```
Não cria sessão HTTP no servidor: cada requisição se identifica pelo próprio token. Isso permite rodar
várias instâncias da API sem compartilhar sessão.

```java
  .authorizeHttpRequests(auth -> auth
      .requestMatchers(HttpMethod.POST, "/api/v1/auth/**").permitAll()
      .requestMatchers("/error").permitAll()
      .anyRequest().authenticated())
```
As regras são avaliadas **na ordem**, e a primeira que casar vale:
- login, cadastro, refresh e logout são públicos;
- `/error` é público por um detalhe sutil: quando ocorre um erro, o Tomcat encaminha internamente para
  `/error`. Se essa rota fosse protegida, um erro 400 numa rota pública viraria um 401 confuso;
- todo o resto exige token.

```java
  .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()));
```
Instala o filtro `BearerTokenAuthenticationFilter`. Ele lê `Authorization: Bearer <token>`, valida com o
bean `JwtDecoder` e marca a requisição como autenticada. Se o token for inválido ou estiver ausente numa
rota protegida, responde **401**.

Os demais beans:

| Bean | O que faz |
|---|---|
| `jwtDecoder` | Verifica a assinatura com a chave pública. `createDefaultWithIssuer` confere também a expiração (`exp`), com 60 s de tolerância de relógio, e o emissor (`iss`) |
| `jwtEncoder` | Assina tokens com a chave privada, usando a biblioteca Nimbus que vem com o Spring Security |
| `passwordEncoder` | Gera hashes como `{bcrypt}$2a$10$...`. O prefixo `{bcrypt}` permite trocar de algoritmo no futuro sem invalidar as senhas antigas |
| `corsConfigurationSource` | Libera as origens de `app.cors.allowed-origins`, só para rotas `/api/**` |

### `security/UsuarioLogado.java`
Converte o `sub` (subject) do JWT, onde guardamos o id do usuário, em `UUID`. Fica num lugar só para não
repetir `UUID.fromString(jwt.getSubject())` em todo controller.

### `exception/*` e `GlobalExceptionHandler.java`
**A ideia:** o service lança uma exceção que expressa o problema de negócio, sem saber nada de HTTP. Um
único lugar traduz essa exceção em resposta HTTP.

| Exceção lançada | Resposta |
|---|---|
| `RecursoNaoEncontradoException` | 404 |
| `ConflitoException` | 409 |
| `DataIntegrityViolationException` (o banco recusou, ex.: e-mail duplicado) | 409 |
| `NaoAutenticadoException` | 401 |
| `@Valid` falhou (`MethodArgumentNotValidException`) | 400 com o erro de cada campo |

```java
@RestControllerAdvice            // vale para todos os controllers
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
```
Estender `ResponseEntityExceptionHandler` faz com que os erros internos do Spring MVC (JSON malformado,
método HTTP errado, etc.) também saiam no mesmo formato.

O formato é o **ProblemDetail (RFC 9457)**, um padrão para erros em APIs REST:

```json
{
  "type": "about:blank",
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Um ou mais campos são inválidos.",
  "erros": { "email": "deve ser um endereço de e-mail bem formado", "senha": "o tamanho deve ser entre 8 e 72" }
}
```

O web e o app sempre recebem erros no mesmo formato e podem mostrar `erros.email` embaixo do campo
de e-mail.

---

## 5. Módulo `usuario`

### `domain/Usuario.java` — a entidade
```java
@Entity @Table(name = "usuario")
@NoArgsConstructor(access = AccessLevel.PROTECTED)   // o Hibernate precisa de um construtor vazio
public class Usuario extends EntidadeBase {
    @Column(nullable = false, unique = true) private String email;
    @Enumerated(EnumType.STRING) private UnidadePeso unidadePeso;
    ...
    public Usuario(String nome, String email, String senhaHash) { ... }   // único jeito de criar
    public void atualizarPerfil(String nome, UnidadePeso unidade, Integer descanso) { ... }
}
```
- **Entidade "rica" em vez de cheia de setters:** em vez de `setNome`, `setUnidadePeso`… existe um método
  com significado, `atualizarPerfil`. A regra "campo `null` significa não alterar" mora dentro da
  entidade, e é impossível, por exemplo, trocar a senha por esse caminho.
- **`EnumType.STRING`:** grava `"KG"` no banco. O padrão do JPA (`ORDINAL`) gravaria `0`, e reordenar o
  enum corromperia os dados.
- **`normalizarEmail`:** `trim` + minúsculas. Assim, `Ana@X.com` e `ana@x.com ` são o mesmo usuário no
  login e no cadastro.

### `infrastructure/UsuarioRepository.java`
```java
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByEmail(String email);    // SELECT ... WHERE email = ?
    boolean existsByEmail(String email);            // SELECT 1 ... WHERE email = ? LIMIT 1
}
```
Não há implementação: o Spring Data lê o **nome do método** e gera a consulta. `JpaRepository` já traz
`save`, `findById`, `findAll`, `delete` etc.

### `application/UsuarioService.java`
É a **porta de entrada pública** do módulo: o `auth` usa este service, nunca o repositório.

- **`criar`:** verifica `existsByEmail` e lança `ConflitoException` (409) com uma mensagem amigável.
  Ainda pode acontecer de dois cadastros simultâneos passarem pela checagem ao mesmo tempo. Nesse caso,
  a constraint `UNIQUE` do banco barra o segundo, e o `GlobalExceptionHandler` transforma o erro em 409.
  A checagem dá a mensagem boa; o banco dá a garantia.
- **`atualizarPerfil`:** repare que **não chama `save`**. Dentro de uma transação, o Hibernate acompanha
  as entidades carregadas (*dirty checking*): no commit, ele compara com o estado original e gera o
  `UPDATE` sozinho.
- **`@Transactional(readOnly = true)`** nas consultas: avisa o Hibernate que não haverá escrita, o que
  pula o dirty checking (otimização) e deixa a intenção clara.

### `api/dto/*` e `api/UsuarioController.java`
```java
@GetMapping("/me")
public UsuarioResponse me(@AuthenticationPrincipal Jwt jwt) {
    return UsuarioResponse.de(usuarioService.buscarPorId(UsuarioLogado.id(jwt)));
}
```
- **`@AuthenticationPrincipal Jwt jwt`:** o Spring injeta o token já validado pelo filtro.
- **Rota `/me` em vez de `/usuarios/{id}`:** o id vem do token, então é impossível ver o perfil de outra
  pessoa trocando o número na URL.
- **Por que `UsuarioResponse` e não devolver o `Usuario`?**
  1. a entidade tem `senhaHash`, que vazaria;
  2. mudar uma coluna do banco não pode quebrar o contrato com o app;
  3. serializar entidade JPA pode disparar consultas extras ou erros de *lazy loading*.
- **`AtualizarUsuarioRequest`** tem todos os campos opcionais (semântica de **PATCH**: só altera o que
  vier). As validações do Bean Validation ignoram `null`. Por isso `@Min(0) @Max(900)` só confere o
  descanso quando ele é enviado. `@Pattern(".*\\S.*")` impede um nome feito só de espaços.
- **`@Valid`:** dispara essas validações antes de entrar no método. Se falharem, nem chega no service.

---

## 6. Módulo `auth`

### Por que dois tokens?

| | Access token (JWT) | Refresh token |
|---|---|---|
| Formato | JSON assinado, legível (cole em jwt.io) | 43 caracteres aleatórios, sem significado |
| Validade | 15 min | 30 dias |
| Vai em | toda requisição (`Authorization: Bearer`) | só em `/auth/refresh` e `/auth/logout` |
| A API confere | só a assinatura, **sem consultar o banco** | **no banco** |
| Pode ser revogado? | não (só espera expirar) | sim |

O JWT é rápido porque não precisa de banco, mas não pode ser revogado. Por isso ele dura pouco. O
refresh token pode ser revogado (logout, roubo) e serve para pegar um JWT novo sem pedir a senha de novo.

### `domain/RefreshToken.java`
- Guarda **`usuarioId` (UUID) e não `@ManyToOne Usuario`**. Assim o `auth` não depende da estrutura
  interna da entidade do outro módulo para persistir; é a regra de fronteira entre módulos na prática.
  No banco, a chave estrangeira continua existindo.
- Guarda **`tokenHash`**, nunca o token. Se o banco vazar, os hashes não servem para nada.
- `isRevogado()`, `isExpirado(agora)` e `revogar(agora)` deixam a regra dentro da entidade. Repare que
  `revogar` não sobrescreve uma revogação anterior.

### `application/TokenService.java`
**`gerarAccessToken`** monta as *claims* (as informações dentro do JWT):

| Claim | Valor | Para quê |
|---|---|---|
| `iss` | `caderno-de-treino-api` | quem emitiu; o decoder confere |
| `sub` | id do usuário | quem é o usuário |
| `iat` / `exp` | agora / agora + 15 min | quando foi emitido e quando expira |
| `email`, `nome` | dados do usuário | o web/app mostra o nome sem chamar `/me` |

Em seguida, assina com RS256 (RSA + SHA-256). O resultado tem três partes em Base64:
`cabeçalho.claims.assinatura`.

**`gerarRefreshToken`** usa 32 bytes de `SecureRandom`, o gerador de números aleatórios próprio para
criptografia (`Random` comum é previsível). Em Base64 URL-safe, sem padding, dá 43 caracteres.

**`hash`** usa SHA-256 em hexadecimal (64 caracteres). Senha usa **bcrypt** e refresh token usa
**SHA-256**, e o motivo é o seguinte:
- senha tem pouca entropia (pessoas escolhem `123456`), então precisa de um hash **lento** e com *salt*
  (bcrypt), para dificultar a força bruta;
- o refresh token já tem 256 bits aleatórios: força bruta é impossível, então um hash rápido basta;
- o hash rápido e sem salt é **determinístico**: o mesmo token sempre dá o mesmo hash. É isso que
  permite buscar no banco com `findByTokenHash`. Com bcrypt, que gera um hash diferente a cada vez, não
  daria para buscar.

### `application/AuthService.java`
- **`registrar`:** gera o hash da senha, chama `usuarioService.criar` e emite os tokens. Tudo numa
  transação só: se a emissão falhar, o usuário também não é criado.
- **`login`:**
  - e-mail inexistente e senha errada devolvem **a mesma mensagem**, para não revelar quais e-mails têm
    conta;
  - o `hashFalso` vai um passo além. Como bcrypt é lento de propósito (~100 ms), sem ele um e-mail
    inexistente responderia na hora e um existente demoraria, e um atacante descobriria quais e-mails
    existem pelo tempo de resposta. Comparando com um hash falso, os dois casos levam o mesmo tempo.
- **`renovar` (rotação do refresh token):**
  1. busca o token pelo hash; se não existir, 401;
  2. se **já estiver revogado**, alguém está reusando um token antigo, o que indica que provavelmente
     foi roubado. A API revoga **todas** as sessões do usuário e devolve 401;
  3. se estiver expirado, 401;
  4. senão, revoga o atual e emite um par novo.
- **`@Transactional(noRollbackFor = NaoAutenticadoException.class)`:** no passo 2, a API revoga tudo e
  *depois* lança a exceção. Sem o `noRollbackFor`, a exceção desfaria a revogação, justamente a parte
  importante.
- **`logout`:** revoga o token se ele existir. Se não existir, não faz nada e não dá erro, para não
  revelar se o token era válido.

### `infrastructure/RefreshTokenRepository.java`
```java
@Modifying(clearAutomatically = true, flushAutomatically = true)
@Query("update RefreshToken t set t.revogadoEm = :agora, t.atualizadoEm = :agora where ...")
int revogarTodosDoUsuario(UUID usuarioId, Instant agora);
```
- **`@Query` com JPQL:** a sintaxe parece SQL, mas usa nomes de classe e de atributo (`RefreshToken`,
  `usuarioId`), não de tabela e coluna.
- **Update em massa:** um único `UPDATE` no banco, em vez de carregar token por token. A contrapartida é
  que ele não passa pelas entidades, então:
  - a auditoria automática não roda. Por isso `atualizadoEm` é preenchido à mão;
  - `flushAutomatically` grava as mudanças pendentes antes do update;
  - `clearAutomatically` descarta da memória as entidades que ficaram desatualizadas.

### `api/AuthController.java` e DTOs
- `@ResponseStatus(HttpStatus.CREATED)` faz o cadastro devolver **201**; o logout devolve **204** (sem corpo).
- `RegistrarRequest` limita a senha a **72 caracteres** porque o bcrypt ignora tudo depois do 72º byte.
  Sem o limite, duas senhas longas diferentes poderiam valer como iguais.
- `TokenResponse` usa nomes em inglês (`accessToken`, `tokenType`, `expiresIn`) de propósito: é o padrão
  OAuth2, e bibliotecas de cliente já esperam esses nomes.

---

## 7. Requisições de ponta a ponta

### Cadastro: `POST /api/v1/auth/registrar`
```
App ─HTTP─▶ Tomcat ─▶ filtros do Spring Security
                         └ rota pública (permitAll): passa sem token
          ─▶ AuthController.registrar
                         └ @Valid RegistrarRequest  ── falhou? → 400 (GlobalExceptionHandler)
          ─▶ AuthService.registrar                  ── abre a transação
                ├ passwordEncoder.encode(senha)     → "{bcrypt}$2a$10$..."
                ├ UsuarioService.criar              ── entra na mesma transação
                │     ├ existsByEmail?              ── sim → ConflitoException → 409
                │     └ repository.save(new Usuario)→ INSERT usuario
                └ emitirTokens
                      ├ gerarRefreshToken + hash    → INSERT refresh_token
                      └ gerarAccessToken            → JWT assinado
                                                    ── commit
          ◀─ 201 {"accessToken": "...", "tokenType": "Bearer", "expiresIn": 900, "refreshToken": "..."}
```

### Rota protegida: `GET /api/v1/usuarios/me`
```
App ── Authorization: Bearer eyJhbGciOiJSUzI1NiJ9... ──▶
   BearerTokenAuthenticationFilter
      └ JwtDecoder: assinatura ok? exp no futuro? iss correto?
            não → 401 (o controller nem é chamado)
            sim → requisição autenticada com o Jwt
   UsuarioController.me(@AuthenticationPrincipal Jwt)
      └ UsuarioLogado.id(jwt) → UUID do "sub"
      └ UsuarioService.buscarPorId → SELECT
   ◀─ 200 UsuarioResponse (sem senhaHash)
```

### Renovação com detecção de roubo
```
login            → refresh R1 (ativo)
refresh(R1)      → R1 revogado, emite R2 (ativo)
refresh(R1) !!   → R1 já estava revogado: revoga R2 também → 401
refresh(R2)      → 401: o usuário precisa logar de novo
```
Se um atacante roubou o R1, no máximo uma das partes (o atacante ou você) consegue usá-lo, e a segunda
tentativa derruba as sessões das duas. Esse é exatamente o cenário verificado no `AuthFluxoIntegrationTest`.

---

## 8. Banco: a migration V1

[`V1__usuario_e_auth.sql`](../src/main/resources/db/migration/V1__usuario_e_auth.sql):

- **`CHECK` no banco** (`unidade_peso IN ('KG','LB')`, descanso entre 0 e 900) repete as validações da
  API. É redundante de propósito: o banco é a última barreira, valendo até para um SQL rodado à mão no
  pgAdmin.
- **`REFERENCES usuario (id) ON DELETE CASCADE`:** apagar o usuário apaga os tokens dele.
- **Índice em `refresh_token.usuario_id`:** deixa rápido o "revogar todos do usuário". `token_hash`
  já é indexado pela própria constraint `UNIQUE`.
- **Os nomes das colunas batem com os `@Column(name = ...)` das entidades.** O `ddl-auto=validate`
  confere isso ao subir.

---

## 9. Testes

Há três tipos, do mais rápido para o mais completo:

| Tipo | Arquivos | Sobe o Spring? | Banco? |
|---|---|---|---|
| **Unitário** | `AuthServiceTest`, `TokenServiceTest`, `RsaKeyProviderTest` | não | não |
| **Fatia web** (`@WebMvcTest`) | `AuthControllerTest`, `UsuarioControllerTest` | só a camada web | não |
| **Integração** (`@SpringBootTest` + Testcontainers) | `AuthFluxoIntegrationTest`, `CadernoDeTreinoApiApplicationTests` | inteiro | Postgres real |

**Unitários.** Criam a classe com `new` e passam dependências falsas (**mocks**, do Mockito):
```java
when(passwordEncoder.matches("errada", "{bcrypt}hash")).thenReturn(false);   // programa o mock
assertThatThrownBy(() -> service.login(...)).isInstanceOf(NaoAutenticadoException.class);
verify(repository, never()).save(any());                                    // confere o que (não) foi chamado
```
`ReflectionTestUtils.setField(usuario, "id", ...)` preenche o id, que normalmente é gerado pelo Hibernate.

**`@WebMvcTest(AuthController.class)`.** Sobe só controllers, `@ControllerAdvice`, filtros e conversão
JSON, sem services nem banco:
- `@MockitoBean AuthService` coloca um mock no lugar do service real;
- `@Import({SecurityConfig.class, RsaKeyProvider.class})` é necessário porque a fatia não carrega
  `@Configuration` e `@Component` comuns, e queremos testar com as regras de segurança reais (por exemplo,
  "sem token → 401");
- `.with(jwt().jwt(j -> j.subject(id)))` simula uma requisição autenticada sem precisar gerar um token de
  verdade.

**Integração.** O `TestcontainersConfiguration` declara um container `postgres:18-alpine`, e
`@ServiceConnection` faz o Spring apontar o datasource para ele sozinho. Com
`@Testcontainers(disabledWithoutDocker = true)`, sem Docker esses testes são **pulados** (não falham).
É por isso que aparece `Skipped: 2` quando você roda `.\mvnw.cmd test`.

---

## 10. Exercícios para fixar

1. Rode a API com o perfil `local`, crie um usuário pelo `Invoke-RestMethod` do README e cole o
   `accessToken` em jwt.io. Identifique `sub`, `exp` e `iss`.
2. No pgAdmin, veja a linha em `refresh_token` e confirme que o valor salvo é o hash, não o token que
   você recebeu.
3. Mude `app.jwt.access-token-ttl` para `1m`, gere um token, espere 1 minuto e chame `/usuarios/me`.
   Você deve receber 401.
4. Adicione um campo `@Column private String apelido;` em `Usuario` sem criar migration e suba a API. Leia
   o erro do `ddl-auto=validate` (ele diz qual coluna está faltando). Depois **remova o campo**: se você
   criasse uma migration para ele, ela ocuparia o número V2, que está reservado para o módulo `exercicio`.
5. Escreva um teste em `UsuarioControllerTest` que mande `{"nome": "   "}` no PATCH e espere 400.
