package br.com.cadernodetreino.api.sincronizacao.application;

import br.com.cadernodetreino.api.exercicio.application.ExercicioService;
import br.com.cadernodetreino.api.plano.application.PlanoService;
import br.com.cadernodetreino.api.sessao.application.SessaoService;
import br.com.cadernodetreino.api.sincronizacao.dto.ExclusaoResponse;
import br.com.cadernodetreino.api.sincronizacao.dto.SincronizacaoResponse;
import br.com.cadernodetreino.api.sincronizacao.infrastructure.RegistroExcluidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Sincronização "puxada" pelo app: GET /sync?desde=X devolve tudo que mudou a partir de X.
 * <p>
 * O envio de dados (app → API) não precisa de endpoint especial: o app reenvia os mesmos POSTs
 * de sempre (iniciar treino, registrar série...), com os ids que ele mesmo gerou, e a API os trata
 * como idempotentes.
 */
@Service
@RequiredArgsConstructor
public class SincronizacaoService {

    /**
     * Margem de segurança. Uma transação que começou antes desta consulta pode gravar um
     * atualizado_em um pouco ANTERIOR a "agora" e só confirmar (commit) depois. Recuar o próximo
     * "desde" garante que ela apareça na próxima sincronização. O custo é receber alguns registros
     * repetidos, o que é inofensivo: o app só substitui pelo mesmo conteúdo.
     */
    static final Duration MARGEM = Duration.ofMinutes(1);

    private final ExercicioService exercicioService;
    private final PlanoService planoService;
    private final SessaoService sessaoService;
    private final RegistroExcluidoRepository exclusoes;
    private final Clock clock;

    @Transactional(readOnly = true)
    public SincronizacaoResponse alteracoesDesde(UUID usuarioId, Instant desde) {
        Instant agora = clock.instant();
        List<ExclusaoResponse> excluidos = desde == null
                ? List.of()   // primeira sincronização: o app ainda não tem nada para apagar
                : exclusoes.findByUsuarioIdAndExcluidoEmGreaterThanEqual(usuarioId, desde).stream()
                        .map(r -> new ExclusaoResponse(r.getId(), r.getTipo(), r.getExcluidoEm()))
                        .toList();
        return new SincronizacaoResponse(
                agora.minus(MARGEM),
                exercicioService.alteradosDesde(usuarioId, desde),
                planoService.alteradosDesde(usuarioId, desde),
                sessaoService.alteradasDesde(usuarioId, desde),
                excluidos);
    }
}
