package br.com.cadernodetreino.api.corpo.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Registro de uma foto. A imagem em si fica no storage (S3/MinIO), no caminho {@link #chaveStorage};
 * o banco guarda só os dados sobre ela.
 */
@Getter
@Entity
@Table(name = "foto_progresso")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FotoProgresso extends EntidadeBase {

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    @Column(nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AnguloFoto angulo;

    @Column(name = "content_type", nullable = false, length = 30)
    private String contentType;

    @Column(name = "chave_storage", nullable = false, updatable = false)
    private String chaveStorage;

    public FotoProgresso(UUID usuarioId, LocalDate data, AnguloFoto angulo, String contentType) {
        this.usuarioId = usuarioId;
        this.data = data;
        this.angulo = angulo;
        this.contentType = contentType;
        // usuarios/{id}/fotos/{idDaFoto}.jpg: um "diretório" por usuário facilita apagar tudo de alguém
        this.chaveStorage = "usuarios/" + usuarioId + "/fotos/" + getId() + extensao(contentType);
    }

    private static String extensao(String contentType) {
        return switch (contentType) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
    }
}
