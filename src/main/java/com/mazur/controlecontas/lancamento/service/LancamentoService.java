package com.mazur.controlecontas.lancamento.service;

import com.mazur.controlecontas.exception.RegraNegocioException;
import com.mazur.controlecontas.lancamento.dto.ConsultaMensal;
import com.mazur.controlecontas.lancamento.dto.LancamentoRequest;
import com.mazur.controlecontas.lancamento.dto.LancamentoResponse;
import com.mazur.controlecontas.lancamento.dto.PaginaResponse;
import com.mazur.controlecontas.lancamento.dto.ResumoMensalResponse;
import com.mazur.controlecontas.lancamento.enums.Recorrencia;
import com.mazur.controlecontas.lancamento.enums.TipoLancamento;
import com.mazur.controlecontas.lancamento.mapper.LancamentoMapper;
import com.mazur.controlecontas.lancamento.model.Lancamento;
import com.mazur.controlecontas.lancamento.repository.LancamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LancamentoService {

    private static final int MINIMO_PARCELAS = 1;
    private static final int MAXIMO_PARCELAS = 24;
    private static final Comparator<Lancamento> MAIS_NOVO_PRIMEIRO =
            Comparator.comparing(Lancamento::getCriadoEm).reversed();

    private final LancamentoRepository lancamentoRepository;
    private final LancamentoMapper lancamentoMapper;

    public LancamentoResponse criar(LancamentoRequest lancamentoRequest) {
        validarNumeroParcelas(lancamentoRequest);

        Lancamento salvo = lancamentoRepository.save(lancamentoMapper.paraEntidade(lancamentoRequest));
        return lancamentoMapper.paraResponse(salvo);
    }

    public ResumoMensalResponse listarPorMes(ConsultaMensal consulta) {
        YearMonth mes = consulta.mes();
        List<Lancamento> lancamentosDoMes = lancamentoRepository
                .findByDataPagamentoLessThanEqual(mes.atEndOfMonth()).stream()
                .filter(lancamento -> lancamento.ocorreNoMes(mes))
                .toList();

        List<LancamentoResponse> lancamentosDoTipo = lancamentosDoMes.stream()
                .filter(lancamento -> lancamento.getTipo() == consulta.tipo())
                .sorted(MAIS_NOVO_PRIMEIRO)
                .map(lancamentoMapper::paraResponse)
                .toList();

        return new ResumoMensalResponse(
                mes.getMonthValue(),
                mes.getYear(),
                consulta.tipo(),
                somarValores(lancamentosDoMes, TipoLancamento.RECEITA),
                somarValores(lancamentosDoMes, TipoLancamento.DESPESA),
                PaginaResponse.de(lancamentosDoTipo, consulta.pagina(), consulta.tamanho()));
    }

    private static BigDecimal somarValores(List<Lancamento> lancamentos, TipoLancamento tipo) {
        return lancamentos.stream()
                .filter(lancamento -> lancamento.getTipo() == tipo)
                .map(Lancamento::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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
