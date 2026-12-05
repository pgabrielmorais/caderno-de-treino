package br.com.cadernodetreino.api.shared.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.DefaultResourceLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class RsaKeyProviderTest {

    @Test
    void carregaChavesDeArquivosPem(@TempDir Path dir) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair par = generator.generateKeyPair();
        Path publica = dir.resolve("public.pem");
        Path privada = dir.resolve("private.pem");
        Files.writeString(publica, pem("PUBLIC KEY", par.getPublic().getEncoded()));
        Files.writeString(privada, pem("PRIVATE KEY", par.getPrivate().getEncoded()));

        RsaKeyProvider provider = new RsaKeyProvider(
                new JwtProperties(null, null, null, publica.toUri().toString(), privada.toUri().toString()),
                new DefaultResourceLoader());

        assertThat(provider.publicKey()).isEqualTo(par.getPublic());
        assertThat(provider.privateKey()).isEqualTo(par.getPrivate());
    }

    @Test
    void semConfiguracaoGeraParEmMemoria() {
        RsaKeyProvider provider = new RsaKeyProvider(
                new JwtProperties(null, null, null, "", ""), new DefaultResourceLoader());

        assertThat(provider.publicKey().getModulus()).isEqualTo(provider.privateKey().getModulus());
    }

    private static String pem(String tipo, byte[] der) {
        String base64 = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(der);
        return "-----BEGIN " + tipo + "-----\n" + base64 + "\n-----END " + tipo + "-----\n";
    }
}
