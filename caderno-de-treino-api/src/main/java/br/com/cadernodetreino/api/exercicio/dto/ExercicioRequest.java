package br.com.cadernodetreino.api.exercicio.dto;

import br.com.cadernodetreino.api.exercicio.domain.Equipamento;
import br.com.cadernodetreino.api.exercicio.domain.GrupoMuscularAlvo;
import br.com.cadernodetreino.api.exercicio.domain.TipoExercicio;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

/**
 * Corpo de POST e PUT /exercicios.
 *
 * @param id     só no POST, opcional: id gerado pelo app (reenviar devolve o já criado)
 * @param versao só no PUT, opcional: versão que o cliente estava editando (409 se mudou)
 */
public record ExercicioRequest(
        UUID id,
        Long versao,
        @NotBlank @Size(max = 120) String nome,
        @NotNull Equipamento equipamento,
        @NotNull TipoExercicio tipo,
        @Size(max = 2000) String instrucoes,
        // @Valid faz a validação "descer" para cada item da lista
        @NotEmpty @Size(max = 6) List<@Valid GrupoMuscularRequest> grupos) {

    public List<GrupoMuscularAlvo> gruposDominio() {
        return grupos.stream().map(GrupoMuscularRequest::paraDominio).toList();
    }
}
