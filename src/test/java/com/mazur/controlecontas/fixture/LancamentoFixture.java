package com.mazur.controlecontas.fixture;

import com.mazur.controlecontas.lancamento.dto.LancamentoRequest;
import com.mazur.controlecontas.lancamento.dto.LancamentoResponse;
import com.mazur.controlecontas.lancamento.enums.Recorrencia;
import com.mazur.controlecontas.lancamento.enums.TipoLancamento;
import com.mazur.controlecontas.lancamento.model.Lancamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LancamentoFixture {

    public static LancamentoRequest request() {
        return requestCom(Recorrencia.PARCELADA, 2);
    }

    public static LancamentoRequest requestCom(Recorrencia recorrencia, Integer numeroParcelas) {
        return new LancamentoRequest(
                "seguro do carro",
                new BigDecimal("137.00"),
                TipoLancamento.DESPESA,
                numeroParcelas,
                recorrencia,
                LocalDate.of(2026, 12, 15));
    }

    public static Lancamento lancamento() {
        return new Lancamento();
    }

    public static LancamentoResponse lancamentoResponse() {
        return new LancamentoResponse(
                1L,
                "seguro do carro",
                new BigDecimal("137.00"),
                TipoLancamento.DESPESA,
                LocalDateTime.now(),
                Recorrencia.PARCELADA,
                2,
                LocalDate.of(2026, 12, 15));
    }
}
