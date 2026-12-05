package br.com.cadernodetreino.api.shared.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Fornece o par de chaves RSA usado para assinar (auth) e validar (resource server) os JWTs.
 * <p>
 * Em produção, configure {@code app.jwt.public-key-location} e {@code app.jwt.private-key-location}.
 * Sem elas, um par é gerado a cada inicialização — ótimo para desenvolvimento, mas todos os tokens
 * emitidos deixam de valer quando a aplicação reinicia.
 */
@Component
public class RsaKeyProvider {

    private static final Logger log = LoggerFactory.getLogger(RsaKeyProvider.class);

    private final RSAPublicKey publicKey;
    private final RSAPrivateKey privateKey;

    public RsaKeyProvider(JwtProperties properties, ResourceLoader resourceLoader) {
        try {
            if (StringUtils.hasText(properties.publicKeyLocation())
                    && StringUtils.hasText(properties.privateKeyLocation())) {
                KeyFactory factory = KeyFactory.getInstance("RSA");
                byte[] publica = lerPem(resourceLoader, properties.publicKeyLocation());
                byte[] privada = lerPem(resourceLoader, properties.privateKeyLocation());
                this.publicKey = (RSAPublicKey) factory.generatePublic(new X509EncodedKeySpec(publica));
                this.privateKey = (RSAPrivateKey) factory.generatePrivate(new PKCS8EncodedKeySpec(privada));
            } else {
                log.warn("Chaves JWT não configuradas (app.jwt.*-key-location): gerando par RSA temporário. "
                        + "Tokens deixam de valer ao reiniciar. Não use assim em produção.");
                KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
                generator.initialize(2048);
                KeyPair par = generator.generateKeyPair();
                this.publicKey = (RSAPublicKey) par.getPublic();
                this.privateKey = (RSAPrivateKey) par.getPrivate();
            }
        } catch (GeneralSecurityException | IOException e) {
            throw new IllegalStateException("Não foi possível carregar as chaves RSA do JWT", e);
        }
    }

    public RSAPublicKey publicKey() {
        return publicKey;
    }

    public RSAPrivateKey privateKey() {
        return privateKey;
    }

    private static byte[] lerPem(ResourceLoader loader, String location) throws IOException {
        try (InputStream in = loader.getResource(location).getInputStream()) {
            String pem = new String(in.readAllBytes(), StandardCharsets.US_ASCII);
            String base64 = pem.replaceAll("-----(BEGIN|END) [A-Z ]+-----", "").replaceAll("\\s", "");
            return Base64.getDecoder().decode(base64);
        }
    }
}
