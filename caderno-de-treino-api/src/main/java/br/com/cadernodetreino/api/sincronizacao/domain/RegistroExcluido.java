package br.com.cadernodetreino.api.sincronizacao.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * "Lápide" (em inglês, <i>tombstone</i>): a marca de que um registro existiu e foi apagado.
 * <p>
 * Quando o app pergunta "o que mudou desde ontem?", um plano apagado não aparece em consulta
 * nenhuma, porque a linha dele não existe mais. A lápide guarda o id e a data da exclusão justamente
 * para responder "apague o plano X também no celular".
 * <p>
 * Não estende EntidadeBase: o id é o do registro apagado, e não precisa de auditoria nem de versão.
 */
@Getter
@Entity
@Table(name = "registro_excluido")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RegistroExcluido {

    @Id
    private UUID id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoRegistro tipo;

    @Column(name = "excluido_em", nullable = false)
    private Instant excluidoEm;

    public RegistroExcluido(UUID id, UUID usuarioId, TipoRegistro tipo, Instant excluidoEm) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.tipo = tipo;
        this.excluidoEm = excluidoEm;
    }
}
