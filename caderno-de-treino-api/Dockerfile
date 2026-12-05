# syntax=docker/dockerfile:1
# ==============================================================================
# Imagem da API em duas etapas ("multi-stage build"):
#   1) build: tem JDK + Maven, compila e gera o .jar
#   2) runtime: só o JRE + o .jar (imagem menor e com menos coisa para atacar)
# Build:  docker build -t caderno-de-treino-api .
# Rodar:  docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=prod -e DB_URL=... caderno-de-treino-api
# ==============================================================================

FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
# Copia primeiro só o que define as dependências: enquanto o pom.xml não mudar, o Docker
# reaproveita esta camada e não baixa tudo de novo a cada build.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src/ src/
# Os testes rodam na CI; aqui só empacotamos
RUN ./mvnw -B -q package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
# Não rodar como root dentro do container
RUN useradd --system --uid 1001 caderno
COPY --from=build /app/target/*.jar app.jar
USER caderno
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
# MaxRAMPercentage: a JVM respeita o limite de memória do container
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
