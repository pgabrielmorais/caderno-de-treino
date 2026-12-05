package br.com.cadernodetreino.api.corpo.dto;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

/**
 * Como enviar a foto: faça um HTTP PUT do arquivo em {@code uploadUrl}, com o cabeçalho
 * {@code Content-Type} igual a {@code contentType}, antes de {@code expiraEm}.
 */
public record FotoUploadResponse(UUID fotoId, URI uploadUrl, String metodo, String contentType, Instant expiraEm) {
}
