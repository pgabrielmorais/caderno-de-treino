package br.com.cadernodetreino.api.corpo.dto;

import br.com.cadernodetreino.api.corpo.domain.AnguloFoto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

/** Pedido de URL para enviar uma foto. */
public record FotoUploadRequest(
        @NotNull @PastOrPresent LocalDate data,
        @NotNull AnguloFoto angulo,
        @NotNull @Pattern(regexp = "image/(jpeg|png|webp)", message = "use image/jpeg, image/png ou image/webp")
        String contentType) {
}
