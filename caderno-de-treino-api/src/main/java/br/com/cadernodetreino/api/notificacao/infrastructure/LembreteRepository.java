package br.com.cadernodetreino.api.notificacao.infrastructure;

import br.com.cadernodetreino.api.notificacao.domain.Lembrete;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LembreteRepository extends JpaRepository<Lembrete, UUID> {

    List<Lembrete> findByUsuarioIdOrderByDiaSemanaAscHorarioAsc(UUID usuarioId);

    Optional<Lembrete> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    List<Lembrete> findByAtivoTrue();
}
