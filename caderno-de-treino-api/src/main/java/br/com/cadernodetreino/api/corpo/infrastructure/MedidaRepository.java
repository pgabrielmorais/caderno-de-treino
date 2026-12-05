package br.com.cadernodetreino.api.corpo.infrastructure;

import br.com.cadernodetreino.api.corpo.domain.MedidaCorporal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedidaRepository extends JpaRepository<MedidaCorporal, UUID> {

    Optional<MedidaCorporal> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    Optional<MedidaCorporal> findByUsuarioIdAndData(UUID usuarioId, LocalDate data);

    List<MedidaCorporal> findByUsuarioIdAndDataBetweenOrderByData(UUID usuarioId, LocalDate de, LocalDate ate);
}
