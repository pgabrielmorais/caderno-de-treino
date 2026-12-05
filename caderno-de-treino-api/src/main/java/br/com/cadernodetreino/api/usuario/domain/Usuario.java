package br.com.cadernodetreino.api.usuario.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Locale;

@Getter
@Entity
@Table(name = "usuario")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario extends EntidadeBase {

    public static final int DESCANSO_PADRAO_SEG = 90;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "unidade_peso", nullable = false, length = 2)
    private UnidadePeso unidadePeso;

    @Column(name = "descanso_padrao_seg", nullable = false)
    private int descansoPadraoSeg;

    public Usuario(String nome, String email, String senhaHash) {
        this.nome = nome.trim();
        this.email = normalizarEmail(email);
        this.senhaHash = senhaHash;
        this.unidadePeso = UnidadePeso.KG;
        this.descansoPadraoSeg = DESCANSO_PADRAO_SEG;
    }

    /** Atualiza só os campos informados (semântica de PATCH). */
    public void atualizarPerfil(String nome, UnidadePeso unidadePeso, Integer descansoPadraoSeg) {
        if (nome != null) {
            this.nome = nome.trim();
        }
        if (unidadePeso != null) {
            this.unidadePeso = unidadePeso;
        }
        if (descansoPadraoSeg != null) {
            this.descansoPadraoSeg = descansoPadraoSeg;
        }
    }

    /** Recebe a senha JÁ com hash: a entidade não sabe (nem deve saber) como o hash é feito. */
    public void alterarSenha(String novoSenhaHash) {
        this.senhaHash = novoSenhaHash;
    }

    public static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
