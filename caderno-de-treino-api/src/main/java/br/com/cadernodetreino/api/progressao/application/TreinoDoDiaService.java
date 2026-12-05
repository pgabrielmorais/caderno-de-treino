package br.com.cadernodetreino.api.progressao.application;

import br.com.cadernodetreino.api.plano.application.PlanoService;
import br.com.cadernodetreino.api.plano.dto.DivisaoResponse;
import br.com.cadernodetreino.api.plano.dto.PlanoResponse;
import br.com.cadernodetreino.api.progressao.application.SeletorDeDivisao.Escolha;
import br.com.cadernodetreino.api.progressao.application.SeletorDeDivisao.Motivo;
import br.com.cadernodetreino.api.progressao.dto.TreinoDoDiaResponse;
import br.com.cadernodetreino.api.sessao.application.SessaoService;
import br.com.cadernodetreino.api.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * "O que eu treino hoje, e com quanto de carga?" Junta: plano ativo, última divisão treinada, treino
 * aberto, sugestões de carga e conselho de deload. As DECISÕES ficam nas classes puras
 * ({@link SeletorDeDivisao}, CalculadoraProgressao, ConselheiroDeload).
 * <p>
 * Mora no módulo progressao (e não em sessao) porque depende das sugestões de carga; se ficasse em
 * sessao, sessao e progressao dependeriam um do outro.
 */
@Service
@RequiredArgsConstructor
public class TreinoDoDiaService {

    private final PlanoService planoService;
    private final SessaoService sessaoService;
    private final ProgressaoService progressaoService;

    /**
     * @param divisaoId opcional: o usuário quer treinar outra divisão do plano ativo hoje
     */
    @Transactional(readOnly = true)
    public TreinoDoDiaResponse sugerir(UUID usuarioId, LocalDate data, UUID divisaoId) {
        UUID emAndamento = sessaoService.idEmAndamento(usuarioId).orElse(null);

        Optional<PlanoResponse> planoAtivo = planoService.buscarPlanoAtivo(usuarioId);
        if (planoAtivo.isEmpty()) {
            return new TreinoDoDiaResponse(data, null, null, null, Motivo.SEM_PLANO_ATIVO, emAndamento, List.of(),
                    false, null);
        }
        PlanoResponse plano = planoAtivo.get();

        Optional<Escolha> escolha;
        if (divisaoId != null) {
            DivisaoResponse escolhida = plano.divisoes().stream()
                    .filter(d -> d.id().equals(divisaoId))
                    .findFirst()
                    .orElseThrow(() -> new RegraNegocioException("A divisão informada não é do plano ativo."));
            escolha = Optional.of(new Escolha(escolhida, Motivo.ESCOLHIDA_PELO_USUARIO));
        } else {
            Set<UUID> divisaoIds = plano.divisoes().stream().map(DivisaoResponse::id).collect(Collectors.toSet());
            UUID ultima = sessaoService.ultimaDivisaoTreinada(usuarioId, divisaoIds).orElse(null);
            escolha = SeletorDeDivisao.escolher(plano.divisoes(), data.getDayOfWeek(), ultima);
        }

        DivisaoResponse divisao = escolha.map(Escolha::divisao).orElse(null);
        String motivoDeload = progressaoService.avaliarDeload(usuarioId, plano);
        return new TreinoDoDiaResponse(data, plano.id(), plano.nome(), divisao,
                escolha.map(Escolha::motivo).orElse(Motivo.SEM_PLANO_ATIVO),
                emAndamento,
                divisao == null ? List.of() : progressaoService.sugestoes(usuarioId, divisao),
                motivoDeload != null,
                motivoDeload);
    }
}
