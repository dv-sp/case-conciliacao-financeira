package br.com.douglasvieira.conciliacao.controller;

import br.com.douglasvieira.conciliacao.dto.ConciliacaoResponse;
import br.com.douglasvieira.conciliacao.enums.StatusConciliacao;
import br.com.douglasvieira.conciliacao.service.ConciliacaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConciliacaoControllerTest {

    @Mock
    private ConciliacaoService conciliacaoService;

    @InjectMocks
    private ConciliacaoController controller;

    @Test
    @DisplayName("Deve retornar 200 quando conciliação existe")
    void buscarPorId_existente_retorna200() {
        var response = ConciliacaoResponse.builder()
                .id("abc123")
                .valor(new BigDecimal("1500.00"))
                .status(StatusConciliacao.CONCILIADO)
                .build();

        when(conciliacaoService.buscarPorId("abc123"))
                .thenReturn(Optional.of(response));

        var result = controller.buscarPorId("abc123");

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().getStatus())
                .isEqualTo(StatusConciliacao.CONCILIADO);
        verify(conciliacaoService, times(1)).buscarPorId("abc123");
    }

    @Test
    @DisplayName("Deve retornar 404 quando conciliação não existe")
    void buscarPorId_inexistente_retorna404() {
        when(conciliacaoService.buscarPorId("inexistente"))
                .thenReturn(Optional.empty());

        var result = controller.buscarPorId("inexistente");

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Deve filtrar por status corretamente")
    void listar_comFiltroStatus_retornaPageFiltrada() {
        var pageable = PageRequest.of(0, 20);
        Page<ConciliacaoResponse> page = new PageImpl<>(
                List.of(ConciliacaoResponse.builder()
                        .status(StatusConciliacao.REVISAO_HUMANA)
                        .build())
        );

        when(conciliacaoService.listar(StatusConciliacao.REVISAO_HUMANA, pageable))
                .thenReturn(page);

        var result = controller.listar(0, 20, StatusConciliacao.REVISAO_HUMANA);

        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().getContent()).hasSize(1);
        verify(conciliacaoService).listar(StatusConciliacao.REVISAO_HUMANA, pageable);
    }
}
