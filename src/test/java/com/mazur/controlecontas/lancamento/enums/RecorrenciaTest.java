package com.mazur.controlecontas.lancamento.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecorrenciaTest {

    private static final LocalDate DATA_PAGAMENTO = LocalDate.of(2026, 1, 10);

    @Nested
    @DisplayName("AVULSA")
    class Avulsa {

        @ParameterizedTest
        @ValueSource(strings = {"2026-01"})
        @DisplayName("Deve ocorrer somente no mês da data de pagamento")
        void deveOcorrerNoMesDaDataPagamento(String mes) {
            assertTrue(Recorrencia.AVULSA.ocorreNoMes(DATA_PAGAMENTO, null, YearMonth.parse(mes)));
        }

        @ParameterizedTest
        @ValueSource(strings = {"2025-12", "2026-02", "2027-01"})
        @DisplayName("Não deve ocorrer em outros meses")
        void naoDeveOcorrerEmOutrosMeses(String mes) {
            assertFalse(Recorrencia.AVULSA.ocorreNoMes(DATA_PAGAMENTO, null, YearMonth.parse(mes)));
        }
    }

    @Nested
    @DisplayName("FIXA")
    class Fixa {

        @ParameterizedTest
        @ValueSource(strings = {"2026-01", "2026-02", "2026-12", "2030-06"})
        @DisplayName("Deve ocorrer no mês da data de pagamento e em todos os meses seguintes")
        void deveOcorrerAPartirDoMesDaDataPagamento(String mes) {
            assertTrue(Recorrencia.FIXA.ocorreNoMes(DATA_PAGAMENTO, null, YearMonth.parse(mes)));
        }

        @ParameterizedTest
        @ValueSource(strings = {"2025-12", "2025-01"})
        @DisplayName("Não deve ocorrer antes do mês da data de pagamento")
        void naoDeveOcorrerAntesDoMesDaDataPagamento(String mes) {
            assertFalse(Recorrencia.FIXA.ocorreNoMes(DATA_PAGAMENTO, null, YearMonth.parse(mes)));
        }
    }

    @Nested
    @DisplayName("PARCELADA")
    class Parcelada {

        private static final int TRES_PARCELAS = 3;

        @ParameterizedTest
        @ValueSource(strings = {"2026-01", "2026-02", "2026-03"})
        @DisplayName("Deve ocorrer do mês da data de pagamento até a última parcela")
        void deveOcorrerDuranteAsParcelas(String mes) {
            assertTrue(Recorrencia.PARCELADA.ocorreNoMes(DATA_PAGAMENTO, TRES_PARCELAS, YearMonth.parse(mes)));
        }

        @ParameterizedTest
        @ValueSource(strings = {"2025-12", "2026-04", "2027-01"})
        @DisplayName("Não deve ocorrer antes da primeira nem depois da última parcela")
        void naoDeveOcorrerForaDasParcelas(String mes) {
            assertFalse(Recorrencia.PARCELADA.ocorreNoMes(DATA_PAGAMENTO, TRES_PARCELAS, YearMonth.parse(mes)));
        }

        @ParameterizedTest
        @ValueSource(strings = {"2026-12", "2027-01"})
        @DisplayName("Deve atravessar a virada do ano")
        void deveAtravessarAViradaDoAno(String mes) {
            LocalDate dezembro = LocalDate.of(2026, 12, 15);

            assertTrue(Recorrencia.PARCELADA.ocorreNoMes(dezembro, 2, YearMonth.parse(mes)));
        }
    }
}
