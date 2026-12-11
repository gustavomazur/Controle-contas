package com.mazur.controlecontas.lancamento.mapper;

import com.mazur.controlecontas.lancamento.dto.LancamentoRequest;
import com.mazur.controlecontas.lancamento.dto.LancamentoResponse;
import com.mazur.controlecontas.lancamento.model.Lancamento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LancamentoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "pago", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    Lancamento paraEntidade(LancamentoRequest request);

    LancamentoResponse paraResponse(Lancamento lancamento);
}
