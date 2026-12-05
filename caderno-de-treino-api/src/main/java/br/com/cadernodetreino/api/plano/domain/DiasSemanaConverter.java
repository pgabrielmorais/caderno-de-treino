package br.com.cadernodetreino.api.plano.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Converte o Set&lt;DayOfWeek&gt; do Java para o texto guardado na coluna dias_semana, e vice-versa.
 * <pre>
 *   {MONDAY, WEDNESDAY, FRIDAY}  &lt;--&gt;  "1,3,5"
 * </pre>
 * Um AttributeConverter é o jeito do JPA de guardar um tipo que o banco não conhece. O Hibernate
 * chama convertToDatabaseColumn ao gravar e convertToEntityAttribute ao ler.
 * DayOfWeek.getValue() segue a ISO-8601: 1 = segunda ... 7 = domingo.
 */
@Converter
public class DiasSemanaConverter implements AttributeConverter<Set<DayOfWeek>, String> {

    @Override
    public String convertToDatabaseColumn(Set<DayOfWeek> dias) {
        if (dias == null || dias.isEmpty()) {
            return "";
        }
        // EnumSet itera na ordem do enum (segunda → domingo): o texto sai sempre ordenado
        return EnumSet.copyOf(dias).stream()
                .map(d -> String.valueOf(d.getValue()))
                .collect(Collectors.joining(","));
    }

    @Override
    public Set<DayOfWeek> convertToEntityAttribute(String texto) {
        if (texto == null || texto.isBlank()) {
            return EnumSet.noneOf(DayOfWeek.class);
        }
        return Arrays.stream(texto.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .map(DayOfWeek::of)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(DayOfWeek.class)));
    }
}
