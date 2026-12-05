package br.com.cadernodetreino.api.notificacao.application;

import br.com.cadernodetreino.api.notificacao.domain.DispositivoPush;
import br.com.cadernodetreino.api.notificacao.domain.Lembrete;
import br.com.cadernodetreino.api.notificacao.domain.PreferenciaNotificacao;
import br.com.cadernodetreino.api.notificacao.dto.DispositivoRequest;
import br.com.cadernodetreino.api.notificacao.dto.LembreteRequest;
import br.com.cadernodetreino.api.notificacao.dto.LembreteResponse;
import br.com.cadernodetreino.api.notificacao.dto.PreferenciaRequest;
import br.com.cadernodetreino.api.notificacao.dto.PreferenciaResponse;
import br.com.cadernodetreino.api.notificacao.infrastructure.DispositivoRepository;
import br.com.cadernodetreino.api.notificacao.infrastructure.EnviadorPush;
import br.com.cadernodetreino.api.notificacao.infrastructure.LembreteRepository;
import br.com.cadernodetreino.api.notificacao.infrastructure.PreferenciaRepository;
import br.com.cadernodetreino.api.sessao.application.SessaoService;
import br.com.cadernodetreino.api.shared.exception.RecursoNaoEncontradoException;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificacaoService {

    static final String FUSO_PADRAO = "America/Sao_Paulo";

    private final DispositivoRepository dispositivoRepository;
    private final LembreteRepository lembreteRepository;
    private final PreferenciaRepository preferenciaRepository;
    private final EnviadorPush enviadorPush;
    private final SessaoService sessaoService;
    private final Clock clock;

    // ---------------------------------------------------------------- dispositivos

    /** Upsert pelo token: o app chama isto a cada login/abertura, sem precisar saber se já registrou. */
    @Transactional
    public void registrarDispositivo(UUID usuarioId, DispositivoRequest request) {
        Instant agora = clock.instant();
        dispositivoRepository.findByToken(request.token()).ifPresentOrElse(
                d -> d.vincular(usuarioId, request.plataforma(), agora),
                () -> dispositivoRepository.save(
                        new DispositivoPush(usuarioId, request.token(), request.plataforma(), agora)));
    }

    /** Chamado no logout: o aparelho para de receber avisos desta conta. */
    @Transactional
    public void removerDispositivo(UUID usuarioId, String token) {
        dispositivoRepository.deleteByTokenAndUsuarioId(token, usuarioId);
    }

    // ---------------------------------------------------------------- lembretes

    @Transactional(readOnly = true)
    public List<LembreteResponse> listarLembretes(UUID usuarioId) {
        return lembreteRepository.findByUsuarioIdOrderByDiaSemanaAscHorarioAsc(usuarioId).stream()
                .map(LembreteResponse::de).toList();
    }

    @Transactional
    public LembreteResponse criarLembrete(UUID usuarioId, LembreteRequest request) {
        Lembrete lembrete = new Lembrete(usuarioId);
        aplicar(lembrete, request);
        // saveAndFlush: se já existir lembrete no mesmo dia e horário, a UNIQUE estoura aqui → 409
        return LembreteResponse.de(lembreteRepository.saveAndFlush(lembrete));
    }

    @Transactional
    public LembreteResponse atualizarLembrete(UUID usuarioId, UUID id, LembreteRequest request) {
        Lembrete lembrete = buscarLembrete(usuarioId, id);
        aplicar(lembrete, request);
        lembreteRepository.flush();
        return LembreteResponse.de(lembrete);
    }

    @Transactional
    public void excluirLembrete(UUID usuarioId, UUID id) {
        lembreteRepository.delete(buscarLembrete(usuarioId, id));
    }

    private Lembrete buscarLembrete(UUID usuarioId, UUID id) {
        return lembreteRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Lembrete não encontrado."));
    }

    private static void aplicar(Lembrete lembrete, LembreteRequest request) {
        lembrete.configurar(request.diaSemana(), request.horario(), fuso(request.fusoHorario()),
                request.ativo() == null || request.ativo());
    }

    private static ZoneId fuso(String texto) {
        if (texto == null || texto.isBlank()) {
            return ZoneId.of(FUSO_PADRAO);
        }
        try {
            return ZoneId.of(texto);
        } catch (DateTimeException e) {
            throw new RegraNegocioException("Fuso horário desconhecido: " + texto + " (ex.: America/Sao_Paulo).");
        }
    }

    // ---------------------------------------------------------------- preferências

    @Transactional(readOnly = true)
    public PreferenciaResponse preferencias(UUID usuarioId) {
        return PreferenciaResponse.de(preferencia(usuarioId));
    }

    @Transactional
    public PreferenciaResponse alterarPreferencias(UUID usuarioId, PreferenciaRequest request) {
        PreferenciaNotificacao p = preferencia(usuarioId);
        p.alterar(request.avisarInatividade(), request.diasInatividade());
        return PreferenciaResponse.de(preferenciaRepository.save(p));
    }

    private PreferenciaNotificacao preferencia(UUID usuarioId) {
        return preferenciaRepository.findById(usuarioId).orElseGet(() -> PreferenciaNotificacao.padrao(usuarioId));
    }

    // ---------------------------------------------------------------- envios (chamados pelo agendador)

    /** Envia os lembretes cujo dia/horário (no fuso de cada um) é agora. */
    @Transactional
    public int dispararLembretes() {
        Instant agora = clock.instant();
        int enviados = 0;
        for (Lembrete lembrete : lembreteRepository.findByAtivoTrue()) {
            if (!lembrete.deveDispararEm(agora)) {
                continue;
            }
            lembrete.registrarEnvio(agora);
            // Quem já está treinando não precisa ser lembrado
            if (sessaoService.idEmAndamento(lembrete.getUsuarioId()).isEmpty()) {
                enviarParaUsuario(lembrete.getUsuarioId(), "Hora do treino 💪", "Seu treino de hoje está te esperando.");
                enviados++;
            }
        }
        return enviados;
    }

    /** Avisa quem está há X dias sem treinar (só quem tem aparelho cadastrado, uma vez por período parado). */
    @Transactional
    public int avisarInatividade() {
        Instant agora = clock.instant();
        int enviados = 0;
        for (UUID usuarioId : dispositivoRepository.usuariosComDispositivo()) {
            PreferenciaNotificacao p = preferencia(usuarioId);
            Optional<Instant> ultimo = sessaoService.ultimoTreinoFinalizado(usuarioId);
            if (ultimo.isEmpty() || !p.deveAvisarInatividade(ultimo.get(), agora)) {
                continue;
            }
            long dias = Duration.between(ultimo.get(), agora).toDays();
            enviarParaUsuario(usuarioId, "Bora voltar?", "Você está há " + dias + " dias sem treinar.");
            p.registrarAvisoInatividade(agora);
            preferenciaRepository.save(p);
            enviados++;
        }
        return enviados;
    }

    private void enviarParaUsuario(UUID usuarioId, String titulo, String mensagem) {
        for (DispositivoPush d : dispositivoRepository.findByUsuarioId(usuarioId)) {
            try {
                enviadorPush.enviar(d.getToken(), titulo, mensagem);
            } catch (RuntimeException e) {
                // Um aparelho com problema não pode impedir os outros de receberem
                log.warn("Falha ao enviar push para o dispositivo {}: {}", d.getId(), e.getMessage());
            }
        }
    }
}
