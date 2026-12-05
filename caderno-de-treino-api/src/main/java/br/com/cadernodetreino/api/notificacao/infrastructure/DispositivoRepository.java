package br.com.cadernodetreino.api.notificacao.infrastructure;

import br.com.cadernodetreino.api.notificacao.domain.DispositivoPush;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DispositivoRepository extends JpaRepository<DispositivoPush, UUID> {

    Optional<DispositivoPush> findByToken(String token);

    List<DispositivoPush> findByUsuarioId(UUID usuarioId);

    void deleteByTokenAndUsuarioId(String token, UUID usuarioId);

    @Query("select distinct d.usuarioId from DispositivoPush d")
    List<UUID> usuariosComDispositivo();
}
