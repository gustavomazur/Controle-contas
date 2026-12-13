package com.mazur.controlecontas.lancamento.dto;

import com.mazur.controlecontas.lancamento.enums.TipoLancamento;

import java.math.BigDecimal;

public record ResumoMensalResponse(
        int mes,
        int ano,
        TipoLancamento tipo,
        BigDecimal totalReceita,
        BigDecimal totalDespesa,
        PaginaResponse<LancamentoResponse> lancamentos) {
}
