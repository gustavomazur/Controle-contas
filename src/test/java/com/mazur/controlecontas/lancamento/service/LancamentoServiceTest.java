package com.mazur.controlecontas.lancamento.service;

import com.mazur.controlecontas.exception.RegraNegocioException;
import com.mazur.controlecontas.fixture.LancamentoFixture;
import com.mazur.controlecontas.lancamento.dto.ConsultaMensal;
import com.mazur.controlecontas.lancamento.dto.LancamentoRequest;
import com.mazur.controlecontas.lancamento.dto.LancamentoResponse;
import com.mazur.controlecontas.lancamento.dto.ResumoMensalResponse;
import com.mazur.controlecontas.lancamento.enums.Recorrencia;
import com.mazur.controlecontas.lancamento.enums.TipoLancamento;
import com.mazur.controlecontas.lancamento.mapper.LancamentoMapper;
import com.mazur.controlecontas.lancamento.model.Lancamento;
import com.mazur.controlecontas.lancamento.repository.LancamentoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static com.mazur.controlecontas.lancamento.enums.Recorrencia.AVULSA;
import static com.mazur.controlecontas.lancamento.enums.Recorrencia.FIXA;
import static com.mazur.controlecontas.lancamento.enums.Recorrencia.PARCELADA;
import static com.mazur.controlecontas.lancamento.enums.TipoLancamento.DESPESA;
import static com.mazur.controlecontas.lancamento.enums.TipoLancamento.RECEITA;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LancamentoServiceTest {

    @Mock
    private LancamentoMapper lancamentoMapper;

    @Mock
    private LancamentoRepository lancamentoRepository;

    @InjectMocks
    LancamentoService lancamentoService;

    @Test
    @DisplayName("Deve criar Lancamento no service")
    void deveCriarLancamento() {
        LancamentoRequest lancamentoRequest = LancamentoFixture.request();
        LancamentoResponse lancamentoResponse = LancamentoFixture.lancamentoResponse();
        Lancamento lancamento = LancamentoFixture.lancamento();
        when(lancamentoMapper.paraEntidade(lancamentoRequest)).thenReturn(lancamento);
        when(lancamentoRepository.save(lancamento)).thenReturn(lancamento);
        when(lancamentoMapper.paraResponse(lancamento)).thenReturn(lancamentoResponse);

        LancamentoResponse resultado = lancamentoService.criar(lancamentoRequest);

        assertEquals(1L, resultado.id());
        assertEquals("seguro do carro", resultado.descricao());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 24})
    @DisplayName("Deve criar lançamento parcelado com número de parcelas no limite (1 e 24)")
    void deveCriarLancamentoParceladoNosLimites(int numeroParcelas) {
        LancamentoRequest request = LancamentoFixture.requestCom(Recorrencia.PARCELADA, numeroParcelas);
        Lancamento lancamento = LancamentoFixture.lancamento();
        when(lancamentoMapper.paraEntidade(request)).thenReturn(lancamento);
        when(lancamentoRepository.save(lancamento)).thenReturn(lancamento);
        when(lancamentoMapper.paraResponse(lancamento)).thenReturn(LancamentoFixture.lancamentoResponse());

        assertDoesNotThrow(() -> lancamentoService.criar(request));
        verify(lancamentoRepository).save(lancamento);
    }

    @Test
    @DisplayName("Deve lançar exceção quando lançamento parcelado não tiver número de parcelas")
    void deveLancarExcecaoQuandoParceladoSemNumeroParcelas() {
        LancamentoRequest request = LancamentoFixture.requestCom(Recorrencia.PARCELADA, null);

        RegraNegocioException excecao = assertThrows(RegraNegocioException.class,
                () -> lancamentoService.criar(request));

        assertEquals("Lançamento parcelado precisa ter o número de parcelas", excecao.getMessage());
        verify(lancamentoRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 25, 100})
    @DisplayName("Deve lançar exceção quando número de parcelas estiver fora de 1 a 24")
    void deveLancarExcecaoQuandoNumeroParcelasForaDoLimite(int numeroParcelas) {
        LancamentoRequest request = LancamentoFixture.requestCom(Recorrencia.PARCELADA, numeroParcelas);

        RegraNegocioException excecao = assertThrows(RegraNegocioException.class,
                () -> lancamentoService.criar(request));

        assertEquals("Número de parcelas deve ser entre 1 e 24", excecao.getMessage());
        verify(lancamentoRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = Recorrencia.class, names = {"AVULSA", "FIXA"})
    @DisplayName("Deve criar lançamento não parcelado sem número de parcelas")
    void deveCriarLancamentoNaoParceladoSemNumeroParcelas(Recorrencia recorrencia) {
        LancamentoRequest request = LancamentoFixture.requestCom(recorrencia, null);
        Lancamento lancamento = LancamentoFixture.lancamento();
        when(lancamentoMapper.paraEntidade(request)).thenReturn(lancamento);
        when(lancamentoRepository.save(lancamento)).thenReturn(lancamento);
        when(lancamentoMapper.paraResponse(lancamento)).thenReturn(LancamentoFixture.lancamentoResponse());

        assertDoesNotThrow(() -> lancamentoService.criar(request));
        verify(lancamentoRepository).save(lancamento);
    }

    @ParameterizedTest
    @EnumSource(value = Recorrencia.class, names = {"AVULSA", "FIXA"})
    @DisplayName("Deve lançar exceção quando lançamento não parcelado informar número de parcelas")
    void deveLancarExcecaoQuandoNaoParceladoInformarNumeroParcelas(Recorrencia recorrencia) {
        LancamentoRequest request = LancamentoFixture.requestCom(recorrencia, 3);

        RegraNegocioException excecao = assertThrows(RegraNegocioException.class,
                () -> lancamentoService.criar(request));

        assertEquals("Lançamento com recorrência " + recorrencia + " não pode ter número de parcelas. "
                        + "Remova o campo numeroParcelas ou altere a recorrência para PARCELADA.",
                excecao.getMessage());
        verify(lancamentoRepository, never()).save(any());
    }

    private static final YearMonth FEVEREIRO_2026 = YearMonth.of(2026, 2);

    /**
     * Cenário de fevereiro/2026:
     * - Receitas no mês: 1 (AVULSA fev, 1000) e 2 (FIXA desde jan, 500) = 1500
     * - Receita fora do mês: 3 (AVULSA jan)
     * - Despesas no mês: 4 (PARCELADA 3x desde dez, 137) e 6 (FIXA desde fev, 80) = 217
     * - Despesa fora do mês: 5 (PARCELADA 2x desde dez: dez e jan)
     */
    private static List<Lancamento> lancamentosAteFevereiro() {
        return List.of(
                LancamentoFixture.lancamentoCom(1L, RECEITA, "1000.00", AVULSA, null,
                        LocalDate.of(2026, 2, 5), LocalDateTime.of(2026, 2, 1, 10, 0)),
                LancamentoFixture.lancamentoCom(2L, RECEITA, "500.00", FIXA, null,
                        LocalDate.of(2026, 1, 10), LocalDateTime.of(2026, 1, 5, 8, 0)),
                LancamentoFixture.lancamentoCom(3L, RECEITA, "300.00", AVULSA, null,
                        LocalDate.of(2026, 1, 20), LocalDateTime.of(2026, 1, 2, 9, 0)),
                LancamentoFixture.lancamentoCom(4L, DESPESA, "137.00", PARCELADA, 3,
                        LocalDate.of(2025, 12, 15), LocalDateTime.of(2025, 12, 1, 9, 0)),
                LancamentoFixture.lancamentoCom(5L, DESPESA, "200.00", PARCELADA, 2,
                        LocalDate.of(2025, 12, 1), LocalDateTime.of(2025, 11, 30, 9, 0)),
                LancamentoFixture.lancamentoCom(6L, DESPESA, "80.00", FIXA, null,
                        LocalDate.of(2026, 2, 10), LocalDateTime.of(2026, 2, 3, 18, 30)));
    }

    private void repositorioRetorna(List<Lancamento> lancamentos) {
        when(lancamentoRepository.findByDataPagamentoLessThanEqual(FEVEREIRO_2026.atEndOfMonth()))
                .thenReturn(lancamentos);
    }

    private void mapperConverteComFixture() {
        when(lancamentoMapper.paraResponse(any(Lancamento.class)))
                .thenAnswer(chamada -> LancamentoFixture.responseDe(chamada.getArgument(0)));
    }

    private static List<Long> idsDe(ResumoMensalResponse resumo) {
        return resumo.lancamentos().conteudo().stream().map(LancamentoResponse::id).toList();
    }

    @Test
    @DisplayName("Deve listar só os lançamentos do tipo filtrado que ocorrem no mês")
    void deveListarSomenteLancamentosDoTipoQueOcorremNoMes() {
        repositorioRetorna(lancamentosAteFevereiro());
        mapperConverteComFixture();

        ResumoMensalResponse resumo = lancamentoService.listarPorMes(
                new ConsultaMensal(DESPESA, FEVEREIRO_2026, 0, 10));

        assertEquals(List.of(6L, 4L), idsDe(resumo));
        assertEquals(DESPESA, resumo.tipo());
        assertEquals(2, resumo.mes());
        assertEquals(2026, resumo.ano());
    }

    @Test
    @DisplayName("Deve calcular total de receita e de despesa do mês, independente do tipo filtrado")
    void deveCalcularTotaisDoMesComReceitasEDespesas() {
        repositorioRetorna(lancamentosAteFevereiro());
        mapperConverteComFixture();

        ResumoMensalResponse resumo = lancamentoService.listarPorMes(
                new ConsultaMensal(RECEITA, FEVEREIRO_2026, 0, 10));

        assertEquals(0, new BigDecimal("1500.00").compareTo(resumo.totalReceita()));
        assertEquals(0, new BigDecimal("217.00").compareTo(resumo.totalDespesa()));
    }

    @Test
    @DisplayName("Deve ordenar pela data e hora de criação, do mais novo para o mais velho")
    void deveOrdenarDoMaisNovoParaOMaisVelho() {
        repositorioRetorna(List.of(
                LancamentoFixture.lancamentoCom(1L, RECEITA, "10.00", AVULSA, null,
                        LocalDate.of(2026, 2, 1), LocalDateTime.of(2026, 2, 1, 8, 0)),
                LancamentoFixture.lancamentoCom(2L, RECEITA, "10.00", AVULSA, null,
                        LocalDate.of(2026, 2, 1), LocalDateTime.of(2026, 2, 1, 20, 0)),
                LancamentoFixture.lancamentoCom(3L, RECEITA, "10.00", AVULSA, null,
                        LocalDate.of(2026, 2, 1), LocalDateTime.of(2026, 1, 31, 23, 59))));
        mapperConverteComFixture();

        ResumoMensalResponse resumo = lancamentoService.listarPorMes(
                new ConsultaMensal(RECEITA, FEVEREIRO_2026, 0, 10));

        assertEquals(List.of(2L, 1L, 3L), idsDe(resumo));
    }

    @Test
    @DisplayName("Deve paginar a lista e informar o total de elementos e de páginas")
    void devePaginarALista() {
        repositorioRetorna(lancamentosAteFevereiro());
        mapperConverteComFixture();

        ResumoMensalResponse resumo = lancamentoService.listarPorMes(
                new ConsultaMensal(RECEITA, FEVEREIRO_2026, 1, 1));

        assertEquals(List.of(2L), idsDe(resumo));
        assertEquals(1, resumo.lancamentos().pagina());
        assertEquals(1, resumo.lancamentos().tamanho());
        assertEquals(2, resumo.lancamentos().totalElementos());
        assertEquals(2, resumo.lancamentos().totalPaginas());
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando a página pedida não existir")
    void deveRetornarListaVaziaQuandoPaginaNaoExistir() {
        repositorioRetorna(lancamentosAteFevereiro());

        ResumoMensalResponse resumo = lancamentoService.listarPorMes(
                new ConsultaMensal(RECEITA, FEVEREIRO_2026, 5, 10));

        assertTrue(resumo.lancamentos().conteudo().isEmpty());
        assertEquals(2, resumo.lancamentos().totalElementos());
    }

    @Test
    @DisplayName("Deve retornar totais zerados e lista vazia quando não houver lançamentos no mês")
    void deveRetornarTotaisZeradosQuandoNaoHouverLancamentos() {
        repositorioRetorna(List.of());

        ResumoMensalResponse resumo = lancamentoService.listarPorMes(
                new ConsultaMensal(DESPESA, FEVEREIRO_2026, 0, 10));

        assertEquals(0, BigDecimal.ZERO.compareTo(resumo.totalReceita()));
        assertEquals(0, BigDecimal.ZERO.compareTo(resumo.totalDespesa()));
        assertTrue(resumo.lancamentos().conteudo().isEmpty());
        assertEquals(0, resumo.lancamentos().totalPaginas());
    }
}
