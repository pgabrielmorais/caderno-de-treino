package br.com.cadernodetreino.api.shared.exception;

import java.time.Duration;

/** Vira HTTP 429 (Too Many Requests), com o cabeçalho Retry-After. */
public class MuitasTentativasException extends RuntimeException {

    private final Duration aguardar;

    public MuitasTentativasException(String mensagem, Duration aguardar) {
        super(mensagem);
        this.aguardar = aguardar;
    }

    public Duration getAguardar() {
        return aguardar;
    }
}
