package br.com.cadernodetreino.api.corpo.application;

import br.com.cadernodetreino.api.corpo.domain.FotoProgresso;
import br.com.cadernodetreino.api.corpo.domain.MedidaCorporal;
import br.com.cadernodetreino.api.corpo.dto.FotoResponse;
import br.com.cadernodetreino.api.corpo.dto.FotoUploadRequest;
import br.com.cadernodetreino.api.corpo.dto.FotoUploadResponse;
import br.com.cadernodetreino.api.corpo.dto.MedidaRequest;
import br.com.cadernodetreino.api.corpo.dto.MedidaResponse;
import br.com.cadernodetreino.api.corpo.infrastructure.FotoRepository;
import br.com.cadernodetreino.api.corpo.infrastructure.MedidaRepository;
import br.com.cadernodetreino.api.shared.armazenamento.ArmazenamentoDeArquivos;
import br.com.cadernodetreino.api.shared.exception.ConflitoException;
import br.com.cadernodetreino.api.shared.exception.RecursoNaoEncontradoException;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import br.com.cadernodetreino.api.usuario.domain.UsuarioExcluidoEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Peso, medidas e fotos de progresso. */
@Slf4j
@Service
@RequiredArgsConstructor
public class CorpoService {

    /** Tempo para o app enviar a foto depois de pedir a URL. */
    private static final Duration VALIDADE_ENVIO = Duration.ofMinutes(10);
    /** Tempo que a URL de exibição continua funcionando. */
    private static final Duration VALIDADE_DOWNLOAD = Duration.ofHours(1);

    private final MedidaRepository medidas;
    private final FotoRepository fotos;
    private final ArmazenamentoDeArquivos armazenamento;
    private final Clock clock;

    // ------------------------------------------------------------------ medidas

    @Transactional(readOnly = true)
    public List<MedidaResponse> listarMedidas(UUID usuarioId, LocalDate de, LocalDate ate) {
        LocalDate fim = ate != null ? ate : LocalDate.now(clock);
        LocalDate inicio = de != null ? de : fim.minusYears(1);
        validarPeriodo(inicio, fim);
        return medidas.findByUsuarioIdAndDataBetweenOrderByData(usuarioId, inicio, fim).stream()
                .map(MedidaResponse::de)
                .toList();
    }

    /**
     * Cria ou atualiza a medição do dia ("upsert"): só existe uma por dia. Também é idempotente pelo id,
     * para o reenvio do app offline.
     */
    @Transactional
    public MedidaResponse registrar(UUID usuarioId, MedidaRequest request) {
        Optional<MedidaCorporal> existente = Optional.ofNullable(request.id())
                .flatMap(id -> medidas.findByIdAndUsuarioId(id, usuarioId))
                .or(() -> medidas.findByUsuarioIdAndData(usuarioId, request.data()));
        MedidaCorporal medida = existente.orElseGet(() -> new MedidaCorporal(request.id(), usuarioId, request.data()));
        medida.registrar(request.data(), request.paraDominio());
        return MedidaResponse.de(medidas.saveAndFlush(medida));
    }

    @Transactional
    public MedidaResponse atualizar(UUID usuarioId, UUID id, MedidaRequest request) {
        MedidaCorporal medida = carregarMedida(usuarioId, id);
        medidas.findByUsuarioIdAndData(usuarioId, request.data())
                .filter(outra -> !outra.getId().equals(id))
                .ifPresent(outra -> {
                    throw new ConflitoException("Já existe uma medição em " + request.data() + ".");
                });
        medida.registrar(request.data(), request.paraDominio());
        return MedidaResponse.de(medida);
    }

    @Transactional
    public void excluirMedida(UUID usuarioId, UUID id) {
        medidas.delete(carregarMedida(usuarioId, id));
    }

    // ------------------------------------------------------------------ fotos

    /**
     * Passo 1 do envio: registra a foto e devolve uma URL pré-assinada. Passo 2 (no app): PUT do
     * arquivo direto nessa URL. A API não recebe os bytes da imagem.
     */
    @Transactional
    public FotoUploadResponse criarEnvioDeFoto(UUID usuarioId, FotoUploadRequest request) {
        FotoProgresso foto = new FotoProgresso(usuarioId, request.data(), request.angulo(), request.contentType());
        // Gera a URL ANTES de gravar: se o storage não estiver configurado (503), nada fica no banco
        URI url = armazenamento.urlParaEnvio(foto.getChaveStorage(), foto.getContentType(), VALIDADE_ENVIO);
        fotos.save(foto);
        return new FotoUploadResponse(foto.getId(), url, "PUT", foto.getContentType(),
                clock.instant().plus(VALIDADE_ENVIO));
    }

    @Transactional(readOnly = true)
    public List<FotoResponse> listarFotos(UUID usuarioId, LocalDate de, LocalDate ate) {
        LocalDate fim = ate != null ? ate : LocalDate.now(clock);
        LocalDate inicio = de != null ? de : fim.minusYears(1);
        validarPeriodo(inicio, fim);
        Instant expira = clock.instant().plus(VALIDADE_DOWNLOAD);
        return fotos.findByUsuarioIdAndDataBetweenOrderByDataDesc(usuarioId, inicio, fim).stream()
                .map(f -> new FotoResponse(f.getId(), f.getData(), f.getAngulo(),
                        armazenamento.urlParaDownload(f.getChaveStorage(), VALIDADE_DOWNLOAD), expira))
                .toList();
    }

    @Transactional
    public void excluirFoto(UUID usuarioId, UUID id) {
        FotoProgresso foto = fotos.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Foto não encontrada."));
        fotos.delete(foto);
        armazenamento.apagar(foto.getChaveStorage());
    }

    /**
     * Conta excluída: apaga os ARQUIVOS das fotos (as linhas o banco apaga em cascata).
     * Lê as chaves agora, enquanto as linhas ainda existem, mas só apaga do storage DEPOIS do commit:
     * se a exclusão da conta falhar e voltar atrás, as fotos continuam lá.
     */
    @EventListener
    public void aoExcluirUsuario(UsuarioExcluidoEvent evento) {
        List<String> chaves = fotos.findByUsuarioId(evento.usuarioId()).stream()
                .map(FotoProgresso::getChaveStorage).toList();
        if (chaves.isEmpty()) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    apagarArquivos(chaves);
                }
            });
        } else {
            apagarArquivos(chaves);
        }
    }

    private void apagarArquivos(List<String> chaves) {
        for (String chave : chaves) {
            try {
                armazenamento.apagar(chave);
            } catch (RuntimeException e) {
                log.warn("Não foi possível apagar o arquivo {}", chave, e);
            }
        }
    }

    // ------------------------------------------------------------------ auxiliares

    private MedidaCorporal carregarMedida(UUID usuarioId, UUID id) {
        return medidas.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Medição não encontrada."));
    }

    private static void validarPeriodo(LocalDate de, LocalDate ate) {
        if (de.isAfter(ate)) {
            throw new RegraNegocioException("A data inicial não pode ser depois da final.");
        }
    }
}
