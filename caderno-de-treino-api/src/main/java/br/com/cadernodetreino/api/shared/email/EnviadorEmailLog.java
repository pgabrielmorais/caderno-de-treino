package br.com.cadernodetreino.api.shared.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Implementação de desenvolvimento: o "e-mail" aparece no console. */
@Slf4j
@Component
class EnviadorEmailLog implements EnviadorEmail {

    @Override
    public void enviar(String para, String assunto, String texto) {
        log.info("[e-mail simulado] para {} | {}\n{}", para, assunto, texto);
    }
}
