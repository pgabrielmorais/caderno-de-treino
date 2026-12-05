package br.com.cadernodetreino.api.exercicio.dto;

import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscular;
import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscularAlvo;
import jakarta.validation.constraints.NotNull;

public record GrupoMuscularRequest(@NotNull GrupoMuscular grupoMuscular, boolean principal) {

    public GrupoMuscularAlvo paraDominio() {
        return new GrupoMuscularAlvo(grupoMuscular, principal);
    }
}
