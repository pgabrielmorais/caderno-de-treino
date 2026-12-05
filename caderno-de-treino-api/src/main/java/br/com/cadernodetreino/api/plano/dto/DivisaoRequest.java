package br.com.cadernodetreino.api.plano.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Uma divisão do plano. A ORDEM das divisões e dos exercícios é a ordem em que aparecem nas listas.
 *
 * @param id         id de uma divisão já existente (editar), id novo gerado pelo app ou null (criar)
 * @param diasSemana dias fixos de treino, ex.: ["MONDAY", "THURSDAY"]. Vazio = segue a sequência
 */
public record DivisaoRequest(
        UUID id,
        @NotBlank @Size(max = 60) String nome,
        Set<DayOfWeek> diasSemana,
        @NotEmpty @Size(max = 20) List<@Valid PrescricaoRequest> exercicios) {

    public Set<DayOfWeek> diasSemanaOuVazio() {
        return diasSemana == null ? Set.of() : diasSemana;
    }
}
