package br.com.cadernodetreino.api.progressao.infrastructure;

import br.com.cadernodetreino.api.progressao.domain.SugestaoCarga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SugestaoCargaRepository extends JpaRepository<SugestaoCarga, UUID> {

    Optional<SugestaoCarga> findByExercicioPrescritoId(UUID exercicioPrescritoId);

    List<SugestaoCarga> findByUsuarioIdAndExercicioPrescritoIdIn(UUID usuarioId, Collection<UUID> prescritoIds);
}
