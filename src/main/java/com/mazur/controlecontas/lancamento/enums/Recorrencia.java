package com.mazur.controlecontas.lancamento.enums;

import java.time.LocalDate;
import java.time.YearMonth;

public enum Recorrencia {

    AVULSA {
        @Override
        public boolean ocorreNoMes(LocalDate dataPagamento, Integer numeroParcelas, YearMonth mes) {
            return YearMonth.from(dataPagamento).equals(mes);
        }
    },

    FIXA {
        @Override
        public boolean ocorreNoMes(LocalDate dataPagamento, Integer numeroParcelas, YearMonth mes) {
            return !mes.isBefore(YearMonth.from(dataPagamento));
        }
    },

    PARCELADA {
        @Override
        public boolean ocorreNoMes(LocalDate dataPagamento, Integer numeroParcelas, YearMonth mes) {
            YearMonth primeiraParcela = YearMonth.from(dataPagamento);
            YearMonth ultimaParcela = primeiraParcela.plusMonths(numeroParcelas - 1L);
            return !mes.isBefore(primeiraParcela) && !mes.isAfter(ultimaParcela);
        }
    };

    public abstract boolean ocorreNoMes(LocalDate dataPagamento, Integer numeroParcelas, YearMonth mes);
}
