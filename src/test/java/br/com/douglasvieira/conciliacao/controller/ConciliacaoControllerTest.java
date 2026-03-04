package br.com.douglasvieira.conciliacao.controller;

import br.com.douglasvieira.conciliacao.dto.ConciliacaoResponse;
import br.com.douglasvieira.conciliacao.enums.StatusConciliacao;
import br.com.douglasvieira.conciliacao.service.ConciliacaoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@WebMvcTest(ConciliacaoController.class)
class ConciliacaoControllerTest {

    @Autowired
    private MockMvc mockMvc; // simula chamadas HTTP sem subir o servidor de verdade

    @Autowired
    private ObjectMapper objectMapper; // converte objetos Java em JSON

    @MockBean
    private ConciliacaoService conciliacaoService; // versão "falsa" do serviço, só para o teste

    @Test
    @DisplayName("GET /conciliacoes/{id} deve retornar 200 quando conciliação existe")
    @WithMockUser(authorities = "SCOPE_conciliacao:read") // simula um usuário logado
    void buscarPorId_existente_retorna200() throws Exception {
        var resposta = ConciliacaoResponse.builder()
            .id("id-123")
            .transacaoOrigem("TX-ABC")
            .valor(new BigDecimal("1500.00"))
            .status(StatusConciliacao.CONCILIADO)
            .build();

        when(conciliacaoService.buscarPorId("id-123")).thenReturn(resposta);

        mockMvc.perform(get("/api/v1/conciliacoes/id-123"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value("id-123"))
            .andExpect(jsonPath("$.status").value("CONCILIADO"));
    }

    @Test
    @DisplayName("GET /conciliacoes/{id} deve retornar 401 sem autenticação")
    void buscarPorId_semAutenticacao_retorna401() throws Exception {
        mockMvc.perform(get("/api/v1/conciliacoes/id-123"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /conciliacoes com body inválido deve retornar 400")
    @WithMockUser(authorities = "SCOPE_conciliacao:write")
    void criar_bodyInvalido_retorna400() throws Exception {
        // mandando um JSON vazio — vai falhar na validação
        String bodyInvalido = "{}";

        mockMvc.perform(post("/api/v1/conciliacoes")
                .contentType(APPLICATION_JSON)
                .content(bodyInvalido))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /conciliacoes válido deve retornar 201")
    @WithMockUser(authorities = "SCOPE_conciliacao:write")
    void criar_bodyValido_retorna201() throws Exception {
        var request = new ConciliacaoController.ConciliacaoRequest(
            "TX-999", new BigDecimal("200.00"));

        var resposta = ConciliacaoResponse.builder()
            .id("novo-id")
            .status(StatusConciliacao.CONCILIADO)
            .build();

        when(conciliacaoService.salvar(org.mockito.ArgumentMatchers.any()))
            .thenReturn(resposta);

        mockMvc.perform(post("/api/v1/conciliacoes")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("novo-id"));
    }
}
