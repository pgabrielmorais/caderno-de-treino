package br.com.cadernodetreino.api.shared.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do Swagger / OpenAPI.
 * <p>
 * O springdoc já descobre sozinho as rotas, os DTOs e as validações lendo os controllers.
 * Esta classe só acrescenta o que ele não tem como adivinhar:
 * <ul>
 *   <li>título, versão e descrição da API;</li>
 *   <li>como a API se autentica (JWT no header Authorization), o que faz aparecer o botão
 *       "Authorize" na tela do Swagger.</li>
 * </ul>
 * Telas: <a href="http://localhost:8080/swagger-ui.html">/swagger-ui.html</a> (interativa) e
 * <a href="http://localhost:8080/v3/api-docs">/v3/api-docs</a> (especificação em JSON, usada para gerar
 * clientes para o web e o app).
 */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    /** Nome do esquema de segurança; os controllers públicos o desligam com @SecurityRequirements(). */
    public static final String BEARER_JWT = "bearer-jwt";

    @Bean
    OpenAPI cadernoDeTreinoOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Caderno de Treino API")
                        .version("v1")
                        .description("""
                                API para planejar e registrar treinos de academia.

                                **Como autenticar aqui no Swagger:**
                                1. Chame `POST /api/v1/auth/registrar` ou `POST /api/v1/auth/login`.
                                2. Copie o valor de `accessToken` da resposta.
                                3. Clique em **Authorize** (cadeado no topo), cole o token e confirme.
                                O token vale 15 minutos; depois disso, use `POST /api/v1/auth/refresh`.
                                """))
                // Declara o tipo de autenticação: HTTP "Bearer", com token no formato JWT
                .components(new Components()
                        .addSecuritySchemes(BEARER_JWT, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                // Aplica esse esquema a TODAS as rotas por padrão (mesma regra do SecurityConfig:
                // tudo exige token, exceto o que for marcado como público)
                .addSecurityItem(new SecurityRequirement().addList(BEARER_JWT));
    }
}
