package com.mazur.controlecontas.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String MENSAGEM_CAMPOS_INVALIDOS = "Existem campos inválidos na requisição";
    private static final String MENSAGEM_JSON_MAL_FORMADO =
            "JSON mal formado. Verifique vírgulas, aspas e chaves no corpo da requisição.";
    private static final Map<Class<?>, String> FORMATOS_ESPERADOS = Map.of(
            LocalDate.class, "AAAA-MM-DD (ex.: 2026-12-15)");

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> tratarRegraNegocio(RegraNegocioException excecao) {
        return badRequest(ErroResponse.de(HttpStatus.BAD_REQUEST.value(), excecao.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarCamposInvalidos(MethodArgumentNotValidException excecao) {
        List<ErroResponse.ErroCampo> erros = excecao.getBindingResult().getFieldErrors().stream()
                .map(erro -> new ErroResponse.ErroCampo(erro.getField(), erro.getDefaultMessage()))
                .toList();

        return badRequest(ErroResponse.comErros(HttpStatus.BAD_REQUEST.value(), MENSAGEM_CAMPOS_INVALIDOS, erros));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarJsonIlegivel(HttpMessageNotReadableException excecao) {
        if (excecao.getCause() instanceof InvalidFormatException formatoInvalido) {
            ErroResponse.ErroCampo erro = new ErroResponse.ErroCampo(
                    nomeDoCampo(formatoInvalido), mensagemFormatoInvalido(formatoInvalido));
            return badRequest(ErroResponse.comErros(
                    HttpStatus.BAD_REQUEST.value(), MENSAGEM_CAMPOS_INVALIDOS, List.of(erro)));
        }

        return badRequest(ErroResponse.de(HttpStatus.BAD_REQUEST.value(), MENSAGEM_JSON_MAL_FORMADO));
    }

    private static ResponseEntity<ErroResponse> badRequest(ErroResponse corpo) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    private static String nomeDoCampo(InvalidFormatException excecao) {
        return excecao.getPath().stream()
                .map(JacksonException.Reference::getPropertyName)
                .collect(Collectors.joining("."));
    }

    private static String mensagemFormatoInvalido(InvalidFormatException excecao) {
        String mensagem = "Valor '%s' inválido".formatted(excecao.getValue());
        Class<?> tipoEsperado = excecao.getTargetType();

        if (tipoEsperado != null && tipoEsperado.isEnum()) {
            return mensagem + ". Valores aceitos: " + valoresAceitos(tipoEsperado);
        }
        if (FORMATOS_ESPERADOS.containsKey(tipoEsperado)) {
            return mensagem + ". Use o formato " + FORMATOS_ESPERADOS.get(tipoEsperado);
        }
        return mensagem + " para este campo";
    }

    private static String valoresAceitos(Class<?> tipoEnum) {
        return Arrays.stream(tipoEnum.getEnumConstants())
                .map(Object::toString)
                .collect(Collectors.joining(", "));
    }
}
