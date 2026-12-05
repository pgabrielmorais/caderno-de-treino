package br.com.cadernodetreino.api.plano.dto;

import br.com.cadernodetreino.api.plano.domain.ObjetivoTreino;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Item da listagem de planos: só o necessário para a tela "Meus planos". */
public record PlanoResumoResponse(
        UUID id,
        String nome,
        ObjetivoTreino objetivo,
        boolean ativo,
        List<String> divisoes,
        Instant criadoEm) {
}
