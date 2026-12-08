package com.mazur.controlecontas.lancamento.dto;

import com.mazur.controlecontas.lancamento.enums.TipoLancamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LancamentoResponse(
        Long id,
        String descricao,
        BigDecimal valor,
        TipoLancamento tipo,
        LocalDate dataVencimento,
        boolean pago,
        LocalDateTime criadoEm
) {
}
