package br.com.cadernodetreino.api.shared.common;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

/**
 * Base de todas as entidades: id UUID, versão e datas de auditoria.
 * <p>
 * <b>Por que o id não é mais {@code @GeneratedValue}?</b> O app funciona offline: ele cria o treino e as
 * séries sem internet e envia depois. Para o reenvio não duplicar nada, o id precisa nascer NO APP e
 * ser o mesmo nas duas tentativas. Então o id nasce aqui mesmo (UUID aleatório), e as fábricas das
 * entidades podem trocá-lo pelo id que o cliente mandou ({@link #usarIdDoCliente}).
 * <p>
 * <b>Por que {@code @Version}?</b>
 * <ol>
 *   <li>Concorrência otimista: se o site e o app editam o mesmo plano ao mesmo tempo, o segundo a
 *       gravar recebe erro (409) em vez de apagar a mudança do primeiro sem ninguém perceber.</li>
 *   <li>Com o id já preenchido, o Spring Data não consegue mais usar "id nulo" para saber se a entidade
 *       é nova. Com um campo de versão do tipo {@code Long}, ele usa "versão nula" = nova
 *       (persist / INSERT), senão existente (merge / UPDATE).</li>
 * </ol>
 */
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class EntidadeBase {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id = UUID.randomUUID();

    /** Incrementada pelo Hibernate a cada UPDATE. null = ainda não foi gravada. */
    @Version
    @Column(nullable = false)
    private Long versao;

    @CreatedDate
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @LastModifiedDate
    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    /** Troca o id gerado pelo informado pelo cliente (se houver). Só faz sentido antes de gravar. */
    protected void usarIdDoCliente(UUID idDoCliente) {
        if (idDoCliente != null) {
            this.id = idDoCliente;
        }
    }

    /**
     * Marca a raiz de um agregado como alterada quando só um FILHO mudou (ex.: corrigiu uma série).
     * Sem isto, o {@code atualizado_em} da sessão não mudaria, e a sincronização do app
     * ({@code GET /sync?desde=}) não perceberia a mudança. Alterar o campo também incrementa a versão.
     */
    public void registrarAlteracao(Instant agora) {
        this.atualizadoEm = agora;
    }
}
