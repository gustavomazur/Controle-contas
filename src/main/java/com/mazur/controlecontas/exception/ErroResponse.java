package com.mazur.controlecontas.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ErroResponse(
        int status,
        String mensagem,
        List<ErroCampo> erros,
        LocalDateTime dataHora) {

    public record ErroCampo(String campo, String mensagem) {
    }

    public static ErroResponse de(int status, String mensagem) {
        return new ErroResponse(status, mensagem, List.of(), LocalDateTime.now());
    }

    public static ErroResponse comErros(int status, String mensagem, List<ErroCampo> erros) {
        return new ErroResponse(status, mensagem, erros, LocalDateTime.now());
    }
}
