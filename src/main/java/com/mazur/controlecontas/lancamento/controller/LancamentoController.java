package com.mazur.controlecontas.lancamento.controller;

import com.mazur.controlecontas.lancamento.dto.ConsultaMensal;
import com.mazur.controlecontas.lancamento.dto.LancamentoRequest;
import com.mazur.controlecontas.lancamento.dto.LancamentoResponse;
import com.mazur.controlecontas.lancamento.dto.ResumoMensalResponse;
import com.mazur.controlecontas.lancamento.enums.TipoLancamento;
import com.mazur.controlecontas.lancamento.service.LancamentoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.YearMonth;

@RestController
@RequestMapping("/lancamentos")
@RequiredArgsConstructor
public class LancamentoController {

    private static final String MENSAGEM_MES = "Mês deve ser entre 1 e 12";
    private static final String MENSAGEM_TAMANHO = "Tamanho da página deve ser entre 1 e 50";

    private final LancamentoService lancamentoService;

    @PostMapping
    public ResponseEntity<LancamentoResponse> criar(@Valid @RequestBody LancamentoRequest request) {
        LancamentoResponse response = lancamentoService.criar(request);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping
    public ResponseEntity<ResumoMensalResponse> listarPorMes(
            @RequestParam TipoLancamento tipo,
            @RequestParam @Min(value = 1, message = MENSAGEM_MES) @Max(value = 12, message = MENSAGEM_MES) int mes,
            @RequestParam int ano,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Página não pode ser negativa") int pagina,
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = MENSAGEM_TAMANHO) @Max(value = 50, message = MENSAGEM_TAMANHO) int tamanho) {

        ConsultaMensal consulta = new ConsultaMensal(tipo, YearMonth.of(ano, mes), pagina, tamanho);
        return ResponseEntity.ok(lancamentoService.listarPorMes(consulta));
    }
}
