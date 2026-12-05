package br.com.cadernodetreino.api.plano.dto;

import br.com.cadernodetreino.api.plano.domain.ObjetivoTreino;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Plano COMPLETO, usado tanto para criar (POST) quanto para editar (PUT).
 * <p>
 * No PUT, a lista enviada é o estado final desejado:
 * <ul>
 *   <li>item com id que já existe no plano → atualiza;</li>
 *   <li>item sem id, ou com um id novo gerado pelo app → cria (com esse id);</li>
 *   <li>item existente que não veio → é apagado.</li>
 * </ul>
 *
 * @param id     só no POST, opcional: id gerado pelo app. Reenviar o mesmo POST devolve o plano já criado
 * @param versao só no PUT, opcional: a versão que o cliente tinha ao começar a editar. Se o plano mudou
 *               desde então (editado em outro dispositivo), a API responde 409 em vez de sobrescrever
 */
public record PlanoRequest(
        UUID id,
        Long versao,
        @NotBlank @Size(max = 100) String nome,
        @NotNull ObjetivoTreino objetivo,
        @Size(max = 1000) String descricao,
        LocalDate dataInicio,
        LocalDate dataFim,
        @Min(2) @Max(16) Integer semanasAteDeload,
        @NotEmpty @Size(max = 7) List<@Valid DivisaoRequest> divisoes) {

    public Set<UUID> exercicioIds() {
        return divisoes.stream()
                .flatMap(d -> d.exercicios().stream())
                .map(PrescricaoRequest::exercicioId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }
}
