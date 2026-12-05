package br.com.cadernodetreino.api.sincronizacao.infrastructure;

import br.com.cadernodetreino.api.sincronizacao.domain.RegistroExcluido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface RegistroExcluidoRepository extends JpaRepository<RegistroExcluido, UUID> {

    List<RegistroExcluido> findByUsuarioIdAndExcluidoEmGreaterThanEqual(UUID usuarioId, Instant desde);
}
