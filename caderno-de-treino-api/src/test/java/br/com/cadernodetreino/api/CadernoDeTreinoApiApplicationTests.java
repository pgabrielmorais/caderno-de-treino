package br.com.cadernodetreino.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Sobe a aplicação inteira contra um Postgres real: valida migrations x entidades. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class CadernoDeTreinoApiApplicationTests {

    @Test
    void contextLoads() {
    }
}
