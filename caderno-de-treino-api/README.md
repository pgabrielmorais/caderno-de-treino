# Caderno de Treino · API

Backend para planejar e registrar treinos de academia. Spring Boot 4.2 · Java 17 · PostgreSQL.

- Arquitetura: [docs/ARQUITETURA.md](docs/ARQUITETURA.md)
- Modelo do banco: [database/README.md](database/README.md)
- Passeio pelo código, arquivo por arquivo: [docs/GUIA-DO-CODIGO.md](docs/GUIA-DO-CODIGO.md)
- Camadas, todas as classes e padrões de projeto: [docs/CLASSES-E-PADROES.md](docs/CLASSES-E-PADROES.md)

## Rodar localmente

### Opção A — PostgreSQL instalado na máquina (perfil `local`, sem Docker)

1. No pgAdmin, crie um banco vazio chamado `caderno_treino`.
2. Copie `config/application-local.properties.example` para `config/application-local.properties`
   e preencha a senha do PostgreSQL. Esse arquivo fica fora do Git.
3. Suba a API:
   ```powershell
   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
   ```

O Flyway cria as tabelas na primeira execução. A API fica em `http://localhost:8080`.

Se o banco, o usuário ou a porta forem outros, ajuste no mesmo arquivo ou use as variáveis
`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME` e `DB_PASSWORD`.

**No IntelliJ:** em *Run → Edit Configurations*, escolha a aplicação e preencha
*Active profiles* com `local`.

### Opção B — Docker

Com o Docker Desktop aberto, basta rodar `.\mvnw.cmd spring-boot:run`. O Postgres do `compose.yaml`
sobe sozinho.

## Testes

```powershell
.\mvnw.cmd test
```

Os testes de integração usam Testcontainers e são pulados quando o Docker não está disponível.

A CI (`.github/workflows/ci.yml`, na raiz do repositório) roda `./mvnw verify` e o build da imagem Docker a cada push e pull request.

## Fotos de progresso (storage)

As fotos vão direto do app para um storage compatível com S3; a API só gera URLs temporárias.
Sem configuração, as rotas de fotos respondem 503 e o resto funciona normalmente.

Em desenvolvimento, o `compose.yaml` já sobe um **MinIO** (console em `http://localhost:9001`,
usuário `minio` / senha `minio123`) e cria o bucket `caderno-fotos`. Para usar, defina:

| Variável | Exemplo (MinIO local) |
|---|---|
| `STORAGE_BUCKET` | `caderno-fotos` |
| `STORAGE_ENDPOINT` | `http://localhost:9000` (vazio = AWS S3) |
| `STORAGE_REGION` | `us-east-1` |
| `STORAGE_ACCESS_KEY` / `STORAGE_SECRET_KEY` | `minio` / `minio123` |

## Notificações e e-mail

Push e e-mail ainda são **simulados**: o conteúdo aparece no log da API (`[push simulado]`,
`[e-mail simulado]`). O link de "esqueci a senha" usa `APP_URL_REDEFINICAO_SENHA`
(padrão `http://localhost:5173/redefinir-senha`). Os jobs agendados (lembretes a cada minuto, aviso de
inatividade 1×/dia) podem ser desligados com `NOTIFICACAO_AGENDADOR=false`.

## Produção

O perfil `prod` (`application-prod.properties`) não tem valores padrão para nada sensível: a API
**não sobe** se faltar alguma destas variáveis.

| Variável | Para quê |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Banco (ex.: `jdbc:postgresql://host:5432/caderno_treino`) |
| `JWT_PRIVATE_KEY_LOCATION`, `JWT_PUBLIC_KEY_LOCATION` | Par de chaves RSA que assina os tokens (ex.: `file:/run/secrets/jwt-private.pem`) |
| `CORS_ALLOWED_ORIGINS` | Endereço do web app (ex.: `https://app.exemplo.com`) |

Gerar o par de chaves (Git Bash ou Linux, com OpenSSL):

```bash
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out jwt-private.pem
openssl rsa -in jwt-private.pem -pubout -out jwt-public.pem
```

Nunca coloque essas chaves no Git. Imagem Docker:

```powershell
docker build -t caderno-de-treino-api .
```

Saúde da API (para o balanceador de carga / Kubernetes): `GET /actuator/health`,
`/actuator/health/liveness` e `/actuator/health/readiness`.

## Testando rápido

```powershell
Invoke-RestMethod -Method Post http://localhost:8080/api/v1/auth/registrar -ContentType "application/json" -Body '{"nome":"Teste","email":"teste@exemplo.com","senha":"senhaForte123"}'
```
