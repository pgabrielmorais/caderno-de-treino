package br.com.cadernodetreino.api.notificacao.infrastructure;

import br.com.cadernodetreino.api.notificacao.domain.PreferenciaNotificacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PreferenciaRepository extends JpaRepository<PreferenciaNotificacao, UUID> {
}
