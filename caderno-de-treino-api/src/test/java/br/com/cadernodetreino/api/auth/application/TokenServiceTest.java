package br.com.cadernodetreino.api.auth.application;

import br.com.cadernodetreino.api.shared.security.JwtProperties;
import br.com.cadernodetreino.api.usuario.domain.Usuario;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TokenServiceTest {

    private final Instant agora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    private final JwtProperties properties =
            new JwtProperties("teste", Duration.ofMinutes(15), Duration.ofDays(30), null, null);

    private TokenService service;
    private NimbusJwtDecoder decoder;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair par = generator.generateKeyPair();
        RSAKey jwk = new RSAKey.Builder((RSAPublicKey) par.getPublic())
                .privateKey((RSAPrivateKey) par.getPrivate()).keyID("k").build();

        service = new TokenService(
                new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(jwk))),
                properties,
                Clock.fixed(agora, ZoneOffset.UTC));
        decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) par.getPublic()).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("teste"));
    }

    @Test
    void accessTokenTemSubjectIssuerEValidade() {
        UUID id = UUID.randomUUID();
        Usuario usuario = new Usuario("Ana", "ana@exemplo.com", "hash");
        ReflectionTestUtils.setField(usuario, "id", id);

        Jwt jwt = decoder.decode(service.gerarAccessToken(usuario));

        assertThat(jwt.getSubject()).isEqualTo(id.toString());
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("teste");
        assertThat(jwt.getClaimAsString("email")).isEqualTo("ana@exemplo.com");
        assertThat(jwt.getIssuedAt()).isEqualTo(agora);
        assertThat(jwt.getExpiresAt()).isEqualTo(agora.plus(Duration.ofMinutes(15)));
    }

    @Test
    void refreshTokensSaoAleatoriosEHashEhDeterministico() {
        String a = service.gerarRefreshToken();
        String b = service.gerarRefreshToken();

        assertThat(a).isNotEqualTo(b).hasSize(43);
        assertThat(service.hash(a)).isEqualTo(service.hash(a)).hasSize(64).isNotEqualTo(service.hash(b));
    }
}
