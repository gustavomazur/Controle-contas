package com.mazur.controlecontas.lancamento.service;

import com.mazur.controlecontas.fixture.LancamentoFixture;
import com.mazur.controlecontas.lancamento.dto.LancamentoRequest;
import com.mazur.controlecontas.lancamento.dto.LancamentoResponse;
import com.mazur.controlecontas.lancamento.enums.TipoLancamento;
import com.mazur.controlecontas.lancamento.mapper.LancamentoMapper;
import com.mazur.controlecontas.lancamento.model.Lancamento;
import com.mazur.controlecontas.lancamento.repository.LancamentoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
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
}