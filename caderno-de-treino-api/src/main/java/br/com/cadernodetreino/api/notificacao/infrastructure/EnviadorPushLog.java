package br.com.cadernodetreino.api.notificacao.infrastructure;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Implementação de desenvolvimento: só escreve no log o que seria enviado.
 * Para enviar de verdade, crie uma implementação com o Firebase Admin SDK (FCM) e registre-a como bean.
 */
@Slf4j
@Component
class EnviadorPushLog implements EnviadorPush {

    @Override
    public void enviar(String token, String titulo, String mensagem) {
        String inicio = token.length() > 12 ? token.substring(0, 12) + "..." : token;
        log.info("[push simulado] para {}: {} — {}", inicio, titulo, mensagem);
    }
}
