package br.com.cadernodetreino.api.notificacao.domain;

import br.com.cadernodetreino.api.shared.common.EntidadeBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/** "Toda segunda às 18:30 (horário de São Paulo), me lembre de treinar." */
@Getter
@Entity
@Table(name = "lembrete")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Lembrete extends EntidadeBase {

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private UUID usuarioId;

    /** ISO-8601: 1 = segunda ... 7 = domingo (mesma numeração do DayOfWeek). */
    @Column(name = "dia_semana", nullable = false)
    private int diaSemana;

    @Column(nullable = false)
    private LocalTime horario;

    @Column(name = "fuso_horario", nullable = false, length = 50)
    private String fusoHorario;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "ultimo_envio_em")
    private Instant ultimoEnvioEm;

    public Lembrete(UUID usuarioId) {
        this.usuarioId = usuarioId;
        this.ativo = true;
    }

    public void configurar(DayOfWeek dia, LocalTime horario, ZoneId fuso, boolean ativo) {
        this.diaSemana = dia.getValue();
        this.horario = horario.truncatedTo(ChronoUnit.MINUTES);
        this.fusoHorario = fuso.getId();
        this.ativo = ativo;
    }

    public DayOfWeek getDia() {
        return DayOfWeek.of(diaSemana);
    }

    /**
     * Está na hora de enviar? Compara dia e hora:minuto NO FUSO DO USUÁRIO: às 18:30 de São Paulo
     * são 21:30 em UTC (o relógio da API).
     */
    public boolean deveDispararEm(Instant agora) {
        if (!ativo) {
            return false;
        }
        ZonedDateTime local = agora.atZone(ZoneId.of(fusoHorario));
        boolean horaCerta = local.getDayOfWeek().getValue() == diaSemana
                && local.toLocalTime().truncatedTo(ChronoUnit.MINUTES).equals(horario);
        // Proteção contra envio duplicado se o agendador rodar duas vezes no mesmo minuto
        boolean jaEnviou = ultimoEnvioEm != null && Duration.between(ultimoEnvioEm, agora).toMinutes() < 5;
        return horaCerta && !jaEnviou;
    }

    public void registrarEnvio(Instant agora) {
        this.ultimoEnvioEm = agora;
    }
}
