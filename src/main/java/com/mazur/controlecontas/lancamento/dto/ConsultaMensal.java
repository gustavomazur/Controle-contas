package com.mazur.controlecontas.lancamento.dto;

import com.mazur.controlecontas.lancamento.enums.TipoLancamento;

import java.time.YearMonth;

public record ConsultaMensal(
        TipoLancamento tipo,
        YearMonth mes,
        int pagina,
        int tamanho) {
}
