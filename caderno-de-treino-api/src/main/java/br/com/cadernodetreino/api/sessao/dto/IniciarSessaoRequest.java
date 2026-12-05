package br.com.cadernodetreino.api.sessao.dto;

import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

/**
 * Corpo de POST /api/v1/sessoes.
 *
 * @param id        opcional: id gerado pelo app. Reenviar o mesmo POST (internet caiu) devolve o treino
 *                  já criado em vez de criar outro
 * @param divisaoId divisão do plano a executar (ex.: "Treino A"); null = treino livre, sem plano
 * @param nome      opcional: se vazio, usa o nome da divisão (ou "Treino livre")
 * @param deload    semana de descarga (cargas reduzidas de propósito): não entra na sugestão de progressão
 * @param inicio    opcional: quando o treino começou (treino feito offline e enviado depois). Padrão: agora
 */
public record IniciarSessaoRequest(
        UUID id,
        UUID divisaoId,
        @Size(max = 100) String nome,
        boolean deload,
        Instant inicio) {
}
