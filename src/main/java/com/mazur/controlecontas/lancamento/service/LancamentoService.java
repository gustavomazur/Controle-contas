package com.mazur.controlecontas.lancamento.service;

import com.mazur.controlecontas.lancamento.dto.LancamentoRequest;
import com.mazur.controlecontas.lancamento.dto.LancamentoResponse;
import com.mazur.controlecontas.lancamento.mapper.LancamentoMapper;
import com.mazur.controlecontas.lancamento.model.Lancamento;
import com.mazur.controlecontas.lancamento.repository.LancamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LancamentoService {

    private final LancamentoRepository lancamentoRepository;
    private final LancamentoMapper lancamentoMapper;

    public LancamentoResponse criar(LancamentoRequest lancamentoRequest) {
        Lancamento salvo = lancamentoRepository.save(lancamentoMapper.paraEntidade(lancamentoRequest));
        return lancamentoMapper.paraResponse(salvo);
    }
}
