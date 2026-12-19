# Caderno de Treino

Planejador e registro de treinos de academia: web para planejar e ver a evolução, app para usar
durante o treino (funciona sem internet).

## Projetos deste repositório

| Pasta | O que é | Tecnologia |
|---|---|---|
| [`caderno-de-treino-api/`](caderno-de-treino-api/README.md) | Backend (API REST) | Java 17 · Spring Boot 4.2 · PostgreSQL |
| [`caderno-de-treino-web/`](caderno-de-treino-web/README.md) | Site *(esqueleto, telas em construção)* | React 19 · TypeScript · Vite |
| `caderno-de-treino-mobile/` *(em breve)* | App | React Native · Expo |

- Arquitetura geral e do backend: [caderno-de-treino-api/docs/ARQUITETURA.md](caderno-de-treino-api/docs/ARQUITETURA.md)
- Arquitetura do site: [caderno-de-treino-web/docs/ARQUITETURA.md](caderno-de-treino-web/docs/ARQUITETURA.md)

## Rodar a API

```powershell
cd caderno-de-treino-api
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Detalhes (banco, variáveis, Docker) no [README da API](caderno-de-treino-api/README.md).

## Rodar o site

```powershell
cd caderno-de-treino-web
pnpm install
pnpm dev
```

Abre em `http://localhost:5173`. Detalhes no [README do site](caderno-de-treino-web/README.md).
