package com.mazur.controlecontas.lancamento.controller;

import com.mazur.controlecontas.exception.RegraNegocioException;
import com.mazur.controlecontas.fixture.LancamentoFixture;
import com.mazur.controlecontas.lancamento.dto.ConsultaMensal;
import com.mazur.controlecontas.lancamento.dto.PaginaResponse;
import com.mazur.controlecontas.lancamento.dto.ResumoMensalResponse;
import com.mazur.controlecontas.lancamento.enums.TipoLancamento;
import com.mazur.controlecontas.lancamento.service.LancamentoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LancamentoController.class)
class LancamentoControllerTest {

    private static final String URL = "/lancamentos";

    private static final String JSON_VALIDO = """
            {
              "descricao": "seguro do carro",
              "valor": 137.00,
              "tipo": "DESPESA",
              "recorrencia": "PARCELADA",
              "numeroParcelas": 2,
              "dataPagamento": "2026-12-15"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LancamentoService lancamentoService;

    @Test
    @DisplayName("Deve retornar 201 com Location ao criar lançamento válido")
    void deveRetornar201AoCriarLancamento() throws Exception {
        when(lancamentoService.criar(any())).thenReturn(LancamentoFixture.lancamentoResponse());

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/lancamentos/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.numeroParcelas").value(2));
    }

    @Test
    @DisplayName("Deve retornar 400 com a mensagem da regra de negócio violada")
    void deveRetornar400QuandoRegraNegocioForViolada() throws Exception {
        String mensagem = "Lançamento com recorrência FIXA não pode ter número de parcelas. "
                + "Remova o campo numeroParcelas ou altere a recorrência para PARCELADA.";
        when(lancamentoService.criar(any())).thenThrow(new RegraNegocioException(mensagem));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(mensagem))
                .andExpect(jsonPath("$.erros", hasSize(0)));
    }

    @Test
    @DisplayName("Deve retornar 400 listando os campos inválidos do request")
    void deveRetornar400ComErrosDosCamposQuandoRequestForInvalido() throws Exception {
        String jsonInvalido = """
                {
                  "descricao": "",
                  "tipo": "DESPESA",
                  "recorrencia": "AVULSA",
                  "dataPagamento": "2026-12-15"
                }
                """;

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("Existem campos inválidos na requisição"))
                .andExpect(jsonPath("$.erros[*].campo", hasItem("descricao")))
                .andExpect(jsonPath("$.erros[*].campo", hasItem("valor")))
                .andExpect(jsonPath("$.erros[*].mensagem", hasItem("Valor é obrigatório")));

        verify(lancamentoService, never()).criar(any());
    }

    @Test
    @DisplayName("Deve retornar 400 explicando quando o JSON estiver mal formado")
    void deveRetornar400QuandoJsonEstiverMalFormado() throws Exception {
        String jsonMalFormado = """
                {
                  "descricao": "seguro do carro",
                  "valor": 137.00,
                """;

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(jsonMalFormado))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value(
                        "JSON mal formado. Verifique vírgulas, aspas e chaves no corpo da requisição."))
                .andExpect(jsonPath("$.erros", hasSize(0)));

        verify(lancamentoService, never()).criar(any());
    }

    @Test
    @DisplayName("Deve retornar 400 quando o valor for negativo")
    void deveRetornar400QuandoValorForNegativo() throws Exception {
        String json = jsonCom("\"seguro do carro\"", "-10.00", "DESPESA", "AVULSA");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("valor"))
                .andExpect(jsonPath("$.erros[0].mensagem").value("Valor deve ser maior que zero"));

        verify(lancamentoService, never()).criar(any());
    }

    @Test
    @DisplayName("Deve retornar 400 quando a descrição não for enviada")
    void deveRetornar400QuandoDescricaoNaoForEnviada() throws Exception {
        String json = jsonCom("null", "137.00", "DESPESA", "AVULSA");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("descricao"))
                .andExpect(jsonPath("$.erros[0].mensagem").value("Descrição é obrigatória"));

        verify(lancamentoService, never()).criar(any());
    }

    @Test
    @DisplayName("Deve retornar 400 listando os valores aceitos quando o tipo for inválido")
    void deveRetornar400QuandoTipoForInvalido() throws Exception {
        String json = jsonCom("\"seguro do carro\"", "137.00", "TRANSFERENCIA", "AVULSA");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Existem campos inválidos na requisição"))
                .andExpect(jsonPath("$.erros[0].campo").value("tipo"))
                .andExpect(jsonPath("$.erros[0].mensagem").value(
                        "Valor 'TRANSFERENCIA' inválido. Valores aceitos: RECEITA, DESPESA"));

        verify(lancamentoService, never()).criar(any());
    }

    @Test
    @DisplayName("Deve retornar 400 listando os valores aceitos quando a recorrência for inválida")
    void deveRetornar400QuandoRecorrenciaForInvalida() throws Exception {
        String json = jsonCom("\"seguro do carro\"", "137.00", "DESPESA", "MENSAL");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Existem campos inválidos na requisição"))
                .andExpect(jsonPath("$.erros[0].campo").value("recorrencia"))
                .andExpect(jsonPath("$.erros[0].mensagem").value(
                        "Valor 'MENSAL' inválido. Valores aceitos: AVULSA, FIXA, PARCELADA"));

        verify(lancamentoService, never()).criar(any());
    }

    @Test
    @DisplayName("Deve retornar 400 mostrando o formato correto quando a data estiver em formato inválido")
    void deveRetornar400QuandoDataPagamentoEstiverEmFormatoInvalido() throws Exception {
        String json = """
                {
                  "descricao": "seguro do carro",
                  "valor": 137.00,
                  "tipo": "DESPESA",
                  "recorrencia": "AVULSA",
                  "dataPagamento": "15/12/2026"
                }
                """;

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Existem campos inválidos na requisição"))
                .andExpect(jsonPath("$.erros[0].campo").value("dataPagamento"))
                .andExpect(jsonPath("$.erros[0].mensagem").value(
                        "Valor '15/12/2026' inválido. Use o formato AAAA-MM-DD (ex.: 2026-12-15)"));

        verify(lancamentoService, never()).criar(any());
    }

    private static ResumoMensalResponse resumoDeFevereiro(int pagina, int tamanho) {
        return new ResumoMensalResponse(2, 2026, TipoLancamento.RECEITA,
                new BigDecimal("1500.00"), new BigDecimal("217.00"),
                new PaginaResponse<>(List.of(LancamentoFixture.lancamentoResponse()), pagina, tamanho, 1, 1));
    }

    @Test
    @DisplayName("Deve listar lançamentos do mês com totais, usando página 0 e tamanho 10 por padrão")
    void deveListarLancamentosDoMesComPaginacaoPadrao() throws Exception {
        ConsultaMensal consultaEsperada = new ConsultaMensal(TipoLancamento.RECEITA, YearMonth.of(2026, 2), 0, 10);
        when(lancamentoService.listarPorMes(consultaEsperada)).thenReturn(resumoDeFevereiro(0, 10));

        mockMvc.perform(get(URL).param("tipo", "RECEITA").param("mes", "2").param("ano", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mes").value(2))
                .andExpect(jsonPath("$.ano").value(2026))
                .andExpect(jsonPath("$.tipo").value("RECEITA"))
                .andExpect(jsonPath("$.totalReceita").value(1500.00))
                .andExpect(jsonPath("$.totalDespesa").value(217.00))
                .andExpect(jsonPath("$.lancamentos.conteudo", hasSize(1)))
                .andExpect(jsonPath("$.lancamentos.pagina").value(0))
                .andExpect(jsonPath("$.lancamentos.tamanho").value(10))
                .andExpect(jsonPath("$.lancamentos.totalElementos").value(1))
                .andExpect(jsonPath("$.lancamentos.totalPaginas").value(1));
    }

    @Test
    @DisplayName("Deve repassar página e tamanho informados para o service")
    void deveRepassarPaginaETamanhoInformados() throws Exception {
        ConsultaMensal consultaEsperada = new ConsultaMensal(TipoLancamento.DESPESA, YearMonth.of(2026, 12), 2, 5);
        when(lancamentoService.listarPorMes(consultaEsperada)).thenReturn(resumoDeFevereiro(2, 5));

        mockMvc.perform(get(URL).param("tipo", "DESPESA").param("mes", "12").param("ano", "2026")
                        .param("pagina", "2").param("tamanho", "5"))
                .andExpect(status().isOk());

        verify(lancamentoService).listarPorMes(consultaEsperada);
    }

    @ParameterizedTest
    @ValueSource(strings = {"tipo", "mes", "ano"})
    @DisplayName("Deve retornar 400 quando um parâmetro obrigatório não for enviado")
    void deveRetornar400QuandoParametroObrigatorioNaoForEnviado(String parametroAusente) throws Exception {
        Map<String, String> parametros = new HashMap<>(Map.of("tipo", "RECEITA", "mes", "2", "ano", "2026"));
        parametros.remove(parametroAusente);
        var requisicao = get(URL);
        parametros.forEach(requisicao::param);

        mockMvc.perform(requisicao)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Existem campos inválidos na requisição"))
                .andExpect(jsonPath("$.erros[0].campo").value(parametroAusente))
                .andExpect(jsonPath("$.erros[0].mensagem").value("Parâmetro obrigatório não informado"));

        verify(lancamentoService, never()).listarPorMes(any());
    }

    @Test
    @DisplayName("Deve retornar 400 listando os valores aceitos quando o tipo da consulta for inválido")
    void deveRetornar400QuandoTipoDaConsultaForInvalido() throws Exception {
        mockMvc.perform(get(URL).param("tipo", "TRANSFERENCIA").param("mes", "2").param("ano", "2026"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("tipo"))
                .andExpect(jsonPath("$.erros[0].mensagem").value(
                        "Valor 'TRANSFERENCIA' inválido. Valores aceitos: RECEITA, DESPESA"));

        verify(lancamentoService, never()).listarPorMes(any());
    }

    @ParameterizedTest
    @CsvSource({
            "mes, 0, Mês deve ser entre 1 e 12",
            "mes, 13, Mês deve ser entre 1 e 12",
            "pagina, -1, Página não pode ser negativa",
            "tamanho, 0, Tamanho da página deve ser entre 1 e 50",
            "tamanho, 51, Tamanho da página deve ser entre 1 e 50"
    })
    @DisplayName("Deve retornar 400 quando mês, página ou tamanho estiverem fora do limite")
    void deveRetornar400QuandoParametroEstiverForaDoLimite(String parametro, String valor, String mensagem)
            throws Exception {
        Map<String, String> parametros = new HashMap<>(Map.of("tipo", "RECEITA", "mes", "2", "ano", "2026"));
        parametros.put(parametro, valor);
        var requisicao = get(URL);
        parametros.forEach(requisicao::param);

        mockMvc.perform(requisicao)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Existem campos inválidos na requisição"))
                .andExpect(jsonPath("$.erros[0].campo").value(parametro))
                .andExpect(jsonPath("$.erros[0].mensagem").value(mensagem));

        verify(lancamentoService, never()).listarPorMes(any());
    }

    private static String jsonCom(String descricao, String valor, String tipo, String recorrencia) {
        return """
                {
                  "descricao": %s,
                  "valor": %s,
                  "tipo": "%s",
                  "recorrencia": "%s",
                  "dataPagamento": "2026-12-15"
                }
                """.formatted(descricao, valor, tipo, recorrencia);
    }
}
