package br.com.cadernodetreino.api.progressao.dto;

import br.com.cadernodetreino.api.plano.dto.DivisaoResponse;
import br.com.cadernodetreino.api.progressao.application.SeletorDeDivisao.Motivo;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Resposta de GET /api/v1/treino-do-dia: a tela inicial do app.
 *
 * @param motivo              por que esta divisão foi escolhida (ver {@link Motivo})
 * @param sessaoEmAndamentoId se já existe um treino aberto, o app deve retomá-lo em vez de iniciar outro
 * @param sugestoes           carga e meta de reps de cada exercício da divisão, na ordem do treino
 * @param deloadRecomendado   true = sugerir ao usuário marcar o treino como deload
 */
public record TreinoDoDiaResponse(
        LocalDate data,
        UUID planoId,
        String planoNome,
        DivisaoResponse divisao,
        Motivo motivo,
        UUID sessaoEmAndamentoId,
        List<SugestaoCargaResponse> sugestoes,
        boolean deloadRecomendado,
        String motivoDeload) {
}
