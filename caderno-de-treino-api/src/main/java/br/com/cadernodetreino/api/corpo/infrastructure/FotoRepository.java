package br.com.cadernodetreino.api.corpo.infrastructure;

import br.com.cadernodetreino.api.corpo.domain.FotoProgresso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FotoRepository extends JpaRepository<FotoProgresso, UUID> {

    Optional<FotoProgresso> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    List<FotoProgresso> findByUsuarioIdAndDataBetweenOrderByDataDesc(UUID usuarioId, LocalDate de, LocalDate ate);

    List<FotoProgresso> findByUsuarioId(UUID usuarioId);
}
