package com.mazur.controlecontas.lancamento.dto;

import java.util.List;

public record PaginaResponse<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas) {

    public static <T> PaginaResponse<T> de(List<T> todos, int pagina, int tamanho) {
        int inicio = (int) Math.min((long) pagina * tamanho, todos.size());
        int fim = Math.min(inicio + tamanho, todos.size());
        int totalPaginas = (int) Math.ceil((double) todos.size() / tamanho);

        return new PaginaResponse<>(todos.subList(inicio, fim), pagina, tamanho, todos.size(), totalPaginas);
    }
}
