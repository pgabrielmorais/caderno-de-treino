package br.com.cadernodetreino.api.sincronizacao.dto;

import br.com.cadernodetreino.api.sincronizacao.domain.TipoRegistro;

import java.time.Instant;
import java.util.UUID;

/** "Apague o registro {id} do tipo {tipo}". */
public record ExclusaoResponse(UUID id, TipoRegistro tipo, Instant excluidoEm) {
}
