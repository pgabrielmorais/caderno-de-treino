package br.com.cadernodetreino.api.auth.application;

import br.com.cadernodetreino.api.shared.exception.MuitasTentativasException;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Freia ataques de força bruta no login: depois de 5 erros em 15 minutos para a mesma chave
 * (e-mail + IP), novas tentativas recebem 429 até a janela passar.
 *
 * <p>Janela deslizante em memória: simples e suficiente para UMA instância da API. Com várias
 * instâncias, cada uma teria sua contagem; aí o certo é guardar no Redis (ou limitar no gateway).
 */
@Component
public class LimitadorDeTentativas {

    static final int MAXIMO = 5;
    static final Duration JANELA = Duration.ofMinutes(15);

    private final Map<String, Deque<Instant>> falhas = new ConcurrentHashMap<>();
    private final Clock clock;

    public LimitadorDeTentativas(Clock clock) {
        this.clock = clock;
    }

    /** Lança 429 se a chave já estourou o limite. Chamar ANTES de conferir a senha. */
    public void verificar(String chave) {
        Instant agora = clock.instant();
        Deque<Instant> lista = falhas.get(chave);
        if (lista == null) {
            return;
        }
        synchronized (lista) {
            descartarAntigas(lista, agora);
            if (lista.size() >= MAXIMO) {
                Duration espera = Duration.between(agora, lista.peekFirst().plus(JANELA));
                throw new MuitasTentativasException(
                        "Muitas tentativas de login. Tente novamente em alguns minutos.", espera);
            }
        }
    }

    public void registrarFalha(String chave) {
        Instant agora = clock.instant();
        Deque<Instant> lista = falhas.computeIfAbsent(chave, k -> new ArrayDeque<>());
        synchronized (lista) {
            descartarAntigas(lista, agora);
            lista.addLast(agora);
        }
        // Faxina simples para o mapa não crescer para sempre
        if (falhas.size() > 10_000) {
            falhas.entrySet().removeIf(e -> {
                synchronized (e.getValue()) {
                    descartarAntigas(e.getValue(), agora);
                    return e.getValue().isEmpty();
                }
            });
        }
    }

    /** Login certo zera a contagem. */
    public void limpar(String chave) {
        falhas.remove(chave);
    }

    private static void descartarAntigas(Deque<Instant> lista, Instant agora) {
        while (!lista.isEmpty() && !lista.peekFirst().isAfter(agora.minus(JANELA))) {
            lista.pollFirst();
        }
    }
}
