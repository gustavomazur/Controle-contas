package com.mazur.controlecontas.lancamento.service;

import com.mazur.controlecontas.exception.RegraNegocioException;
import com.mazur.controlecontas.fixture.LancamentoFixture;
import com.mazur.controlecontas.lancamento.dto.LancamentoRequest;
import com.mazur.controlecontas.lancamento.dto.LancamentoResponse;
import com.mazur.controlecontas.lancamento.enums.Recorrencia;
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
}
