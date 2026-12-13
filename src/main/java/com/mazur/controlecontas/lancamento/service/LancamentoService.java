package com.mazur.controlecontas.lancamento.service;

import com.mazur.controlecontas.exception.RegraNegocioException;
import com.mazur.controlecontas.lancamento.dto.LancamentoRequest;
import com.mazur.controlecontas.lancamento.dto.LancamentoResponse;
import com.mazur.controlecontas.lancamento.enums.Recorrencia;
import com.mazur.controlecontas.lancamento.mapper.LancamentoMapper;
import com.mazur.controlecontas.lancamento.model.Lancamento;
import com.mazur.controlecontas.lancamento.repository.LancamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LancamentoService {

    private static final int MINIMO_PARCELAS = 1;
    private static final int MAXIMO_PARCELAS = 24;

    private final LancamentoRepository lancamentoRepository;
    private final LancamentoMapper lancamentoMapper;

    public LancamentoResponse criar(LancamentoRequest lancamentoRequest) {
        validarNumeroParcelas(lancamentoRequest);

        Lancamento salvo = lancamentoRepository.save(lancamentoMapper.paraEntidade(lancamentoRequest));
        return lancamentoMapper.paraResponse(salvo);
    }

    private void validarNumeroParcelas(LancamentoRequest request) {
        Integer numeroParcelas = request.numeroParcelas();
        boolean ehParcelado = request.recorrencia() == Recorrencia.PARCELADA;

        if (!ehParcelado) {
            if (numeroParcelas != null) {
                throw new RegraNegocioException(
                        "Lançamento com recorrência %s não pode ter número de parcelas. ".formatted(request.recorrencia())
                                + "Remova o campo numeroParcelas ou altere a recorrência para PARCELADA.");
            }
            return;
        }

        if (numeroParcelas == null) {
            throw new RegraNegocioException("Lançamento parcelado precisa ter o número de parcelas");
        }

        if (numeroParcelas < MINIMO_PARCELAS || numeroParcelas > MAXIMO_PARCELAS) {
            throw new RegraNegocioException(
                    "Número de parcelas deve ser entre %d e %d".formatted(MINIMO_PARCELAS, MAXIMO_PARCELAS));
        }
    }
}
