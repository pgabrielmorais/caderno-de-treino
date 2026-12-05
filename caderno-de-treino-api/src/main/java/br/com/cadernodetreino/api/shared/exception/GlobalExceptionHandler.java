package br.com.cadernodetreino.api.shared.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.MismatchedInputException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Converte exceções em respostas no padrão ProblemDetail (RFC 9457).
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ProblemDetail naoEncontrado(RecursoNaoEncontradoException e) {
        return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", e.getMessage());
    }

    @ExceptionHandler(ConflitoException.class)
    ProblemDetail conflito(ConflitoException e) {
        return problema(HttpStatus.CONFLICT, "Conflito", e.getMessage());
    }

    /**
     * Duas requisições alteraram o mesmo registro ao mesmo tempo: o Hibernate percebeu pela coluna
     * "versao" (o UPDATE ... WHERE versao = ? não encontrou a linha) e recusou a segunda.
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail edicaoConcorrente(ObjectOptimisticLockingFailureException e) {
        return problema(HttpStatus.CONFLICT, "Conflito",
                "O registro foi alterado por outra requisição ao mesmo tempo. Recarregue e tente de novo.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail integridade(DataIntegrityViolationException e) {
        return problema(HttpStatus.CONFLICT, "Conflito", "A operação viola uma restrição dos dados.");
    }

    @ExceptionHandler(NaoAutenticadoException.class)
    ProblemDetail naoAutenticado(NaoAutenticadoException e) {
        return problema(HttpStatus.UNAUTHORIZED, "Não autenticado", e.getMessage());
    }

    @ExceptionHandler(AcessoNegadoException.class)
    ProblemDetail acessoNegado(AcessoNegadoException e) {
        return problema(HttpStatus.FORBIDDEN, "Acesso negado", e.getMessage());
    }

    @ExceptionHandler(RegraNegocioException.class)
    ProblemDetail regraNegocio(RegraNegocioException e) {
        return problema(HttpStatus.valueOf(422), "Regra de negócio violada", e.getMessage());
    }

    @ExceptionHandler(ServicoIndisponivelException.class)
    ProblemDetail indisponivel(ServicoIndisponivelException e) {
        return problema(HttpStatus.SERVICE_UNAVAILABLE, "Serviço indisponível", e.getMessage());
    }

    /** 429 + cabeçalho Retry-After (segundos), que diz ao cliente quanto esperar. */
    @ExceptionHandler(MuitasTentativasException.class)
    ResponseEntity<ProblemDetail> muitasTentativas(MuitasTentativasException e) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(e.getAguardar().toSeconds()))
                .body(problema(HttpStatus.TOO_MANY_REQUESTS, "Muitas tentativas", e.getMessage()));
    }

    /** Ordenação por um campo que não existe (ex.: ?sort=campoInventado). Sem isto, viraria erro 500. */
    @ExceptionHandler(PropertyReferenceException.class)
    ProblemDetail ordenacaoInvalida(PropertyReferenceException e) {
        return problema(HttpStatus.BAD_REQUEST, "Ordenação inválida",
                "Não é possível ordenar por '" + e.getPropertyName() + "'.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> erros = new LinkedHashMap<>();
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            erros.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }
        ProblemDetail body = problema(HttpStatus.BAD_REQUEST, "Dados inválidos", "Um ou mais campos são inválidos.");
        body.setProperty("erros", erros);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    /**
     * O JSON chegou, mas não deu para convertê-lo no DTO: sintaxe quebrada ou valor do tipo errado
     * (ex.: "ID_SUPINO" num campo UUID). Sem isto, a resposta seria um genérico "Failed to read request"
     * e o log mostraria algo como "Can only construct UUIDs from byte[16]", que não ajuda ninguém.
     * Aqui dizemos QUAL campo (com o caminho completo, ex.: divisoes[0].exercicios[1].exercicioId)
     * e QUE formato era esperado.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail body = problema(HttpStatus.BAD_REQUEST, "JSON inválido",
                "O corpo da requisição está vazio ou não é um JSON válido.");

        JacksonException jackson = causaDoTipo(ex, JacksonException.class);
        if (jackson instanceof MismatchedInputException tipoErrado && !tipoErrado.getPath().isEmpty()) {
            String campo = caminho(tipoErrado.getPath());
            String mensagem = "valor inválido; " + formatoEsperado(tipoErrado.getTargetType());
            body.setTitle("Dados inválidos");
            body.setDetail("O campo '" + campo + "' tem um valor inválido.");
            body.setProperty("erros", Map.of(campo, mensagem));
        } else if (jackson != null && jackson.getLocation() != null) {
            body.setDetail("JSON malformado perto da linha " + jackson.getLocation().getLineNr()
                    + ", coluna " + jackson.getLocation().getColumnNr() + " (vírgula ou aspas faltando?).");
        }
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    /** [divisoes, 0, exercicios, 1, exercicioId] → "divisoes[0].exercicios[1].exercicioId" */
    private static String caminho(List<JacksonException.Reference> path) {
        StringBuilder sb = new StringBuilder();
        for (JacksonException.Reference ref : path) {
            if (ref.getIndex() >= 0) {
                sb.append('[').append(ref.getIndex()).append(']');
            } else if (ref.getPropertyName() != null) {
                if (!sb.isEmpty()) {
                    sb.append('.');
                }
                sb.append(ref.getPropertyName());
            }
        }
        return sb.toString();
    }

    /** Dica de formato conforme o tipo Java do campo. */
    private static String formatoEsperado(Class<?> tipo) {
        if (tipo == null) {
            return "confira o tipo do valor.";
        }
        if (tipo.isEnum()) {
            return "use um destes: " + Arrays.stream(tipo.getEnumConstants())
                    .map(Object::toString).collect(Collectors.joining(", ")) + ".";
        }
        if (tipo == UUID.class) {
            return "esperado um UUID, ex.: \"3fa85f64-5717-4562-b3fc-2c963f66afa6\".";
        }
        if (tipo == LocalDate.class) {
            return "esperada uma data no formato \"AAAA-MM-DD\".";
        }
        if (tipo == Instant.class) {
            return "esperado data e hora em UTC, ex.: \"2026-12-05T10:30:00Z\".";
        }
        if (tipo == LocalTime.class) {
            return "esperado um horário \"HH:mm\", ex.: \"18:30\".";
        }
        if (Number.class.isAssignableFrom(tipo) || (tipo.isPrimitive() && tipo != boolean.class)) {
            return "esperado um número (sem aspas).";
        }
        if (tipo == Boolean.class || tipo == boolean.class) {
            return "esperado true ou false (sem aspas).";
        }
        if (Collection.class.isAssignableFrom(tipo)) {
            return "esperada uma lista [ ... ].";
        }
        if (tipo == String.class) {
            return "esperado um texto entre aspas.";
        }
        return "esperado um objeto { ... }.";
    }

    private static <T extends Throwable> T causaDoTipo(Throwable e, Class<T> tipo) {
        for (Throwable atual = e; atual != null; atual = atual.getCause()) {
            if (tipo.isInstance(atual)) {
                return tipo.cast(atual);
            }
        }
        return null;
    }

    private static ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detalhe);
        problem.setTitle(titulo);
        return problem;
    }
}
