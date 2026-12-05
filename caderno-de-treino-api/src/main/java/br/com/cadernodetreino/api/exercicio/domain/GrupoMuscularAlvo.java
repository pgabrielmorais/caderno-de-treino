package br.com.cadernodetreino.api.exercicio.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Um músculo trabalhado por um exercício, e se ele é o alvo principal ou secundário.
 * <p>
 * {@code @Embeddable} = objeto de valor: não tem id próprio nem vida própria; existe só dentro de um
 * Exercicio. Cada um vira uma linha da tabela exercicio_grupo_muscular.
 * <p>
 * equals/hashCode (Lombok) são obrigatórios: o Exercicio guarda estes objetos num Set, e o Set usa
 * equals para saber se dois itens são o mesmo.
 */
@Getter
@Embeddable
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GrupoMuscularAlvo {

    @Enumerated(EnumType.STRING)
    @Column(name = "grupo_muscular", nullable = false, length = 20)
    private GrupoMuscular grupoMuscular;

    @Column(nullable = false)
    private boolean principal;
}
