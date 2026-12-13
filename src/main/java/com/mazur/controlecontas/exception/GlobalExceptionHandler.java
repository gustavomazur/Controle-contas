package com.mazur.controlecontas.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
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
    private static final String MENSAGEM_PARAMETRO_OBRIGATORIO = "Parâmetro obrigatório não informado";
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

        return camposInvalidos(erros);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErroResponse> tratarParametrosInvalidos(HandlerMethodValidationException excecao) {
        List<ErroResponse.ErroCampo> erros = excecao.getParameterValidationResults().stream()
                .flatMap(resultado -> resultado.getResolvableErrors().stream()
                        .map(erro -> new ErroResponse.ErroCampo(
                                resultado.getMethodParameter().getParameterName(), erro.getDefaultMessage())))
                .toList();

        return camposInvalidos(erros);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResponse> tratarParametroAusente(MissingServletRequestParameterException excecao) {
        return camposInvalidos(List.of(
                new ErroResponse.ErroCampo(excecao.getParameterName(), MENSAGEM_PARAMETRO_OBRIGATORIO)));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tratarParametroComTipoErrado(MethodArgumentTypeMismatchException excecao) {
        return camposInvalidos(List.of(new ErroResponse.ErroCampo(
                excecao.getName(), mensagemValorInvalido(excecao.getValue(), excecao.getRequiredType()))));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarJsonIlegivel(HttpMessageNotReadableException excecao) {
        if (excecao.getCause() instanceof InvalidFormatException formatoInvalido) {
            return camposInvalidos(List.of(new ErroResponse.ErroCampo(
                    nomeDoCampo(formatoInvalido),
                    mensagemValorInvalido(formatoInvalido.getValue(), formatoInvalido.getTargetType()))));
        }

        return badRequest(ErroResponse.de(HttpStatus.BAD_REQUEST.value(), MENSAGEM_JSON_MAL_FORMADO));
    }

    private static ResponseEntity<ErroResponse> camposInvalidos(List<ErroResponse.ErroCampo> erros) {
        return badRequest(ErroResponse.comErros(HttpStatus.BAD_REQUEST.value(), MENSAGEM_CAMPOS_INVALIDOS, erros));
    }

    private static ResponseEntity<ErroResponse> badRequest(ErroResponse corpo) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corpo);
    }

    private static String nomeDoCampo(InvalidFormatException excecao) {
        return excecao.getPath().stream()
                .map(JacksonException.Reference::getPropertyName)
                .collect(Collectors.joining("."));
    }

    private static String mensagemValorInvalido(Object valor, Class<?> tipoEsperado) {
        String mensagem = "Valor '%s' inválido".formatted(valor);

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
