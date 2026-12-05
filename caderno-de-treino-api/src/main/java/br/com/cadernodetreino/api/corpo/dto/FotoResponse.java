package br.com.cadernodetreino.api.corpo.dto;

import br.com.cadernodetreino.api.corpo.domain.AnguloFoto;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** @param url endereço temporário para exibir a imagem (válido até {@code expiraEm}) */
public record FotoResponse(UUID id, LocalDate data, AnguloFoto angulo, URI url, Instant expiraEm) {
}
