package br.com.douglasvieira.conciliacao.service;

import br.com.douglasvieira.conciliacao.domain.Conciliacao;
import br.com.douglasvieira.conciliacao.dto.ConciliacaoResponse;
import br.com.douglasvieira.conciliacao.enums.StatusConciliacao;
import br.com.douglasvieira.conciliacao.exception.ConciliacaoNotFoundException;
import br.com.douglasvieira.conciliacao.kafka.ConciliacaoEventProducer;
import br.com.douglasvieira.conciliacao.mapper.ConciliacaoMapper;
import br.com.douglasvieira.conciliacao.repository.ConciliacaoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConciliacaoServiceTest {

    @Mock private ConciliacaoRepository repository;
    @Mock private ConciliacaoMapper mapper;
    @Mock private ConciliacaoEventProducer eventProducer;
    @Mock private FraudeDetectionService fraudeDetectionService;

    @InjectMocks
    private ConciliacaoService service;

    @Test
    @DisplayName("buscarPorId deve lançar exceção quando não encontrado")
    void buscarPorId_naoEncontrado_lancaException() {
        when(repository.findById("inexistente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId("inexistente"))
            .isInstanceOf(ConciliacaoNotFoundException.class)
            .hasMessageContaining("inexistente");
    }

    @Test
    @DisplayName("buscarPorId deve retornar response quando encontrado")
    void buscarPorId_encontrado_retornaResponse() {
        var entidade = Conciliacao.builder().id("id1").build();
        var response = ConciliacaoResponse.builder().id("id1").build();

        when(repository.findById("id1")).thenReturn(Optional.of(entidade));
        when(mapper.toResponse(entidade)).thenReturn(response);

        var resultado = service.buscarPorId("id1");

        assertThat(resultado.getId()).isEqualTo("id1");
    }

    @Test
    @DisplayName("salvar com valor alto deve gerar alerta de fraude e publicar evento")
    void salvar_valorAlto_publicaAlertaFraude() {
        var conciliacao = Conciliacao.builder()
            .transacaoOrigem("TX-001")
            .valor(new BigDecimal("600000.00"))
            .build();

        var salvo = Conciliacao.builder().id("abc").status(StatusConciliacao.ALERTA_FRAUDE).build();
        var response = ConciliacaoResponse.builder()
            .id("abc").status(StatusConciliacao.ALERTA_FRAUDE).build();

        when(fraudeDetectionService.avaliar(any())).thenReturn(StatusConciliacao.ALERTA_FRAUDE);
        when(repository.save(any())).thenReturn(salvo);
        when(mapper.toResponse(salvo)).thenReturn(response);

        var resultado = service.salvar(conciliacao);

        assertThat(resultado.getStatus()).isEqualTo(StatusConciliacao.ALERTA_FRAUDE);
        verify(eventProducer).publicarAlertaFraude(response);
        verify(eventProducer, never()).publicarConciliado(any());
    }

    @Test
    @DisplayName("salvar com valor normal deve conciliar e publicar evento correto")
    void salvar_valorNormal_publicaConciliado() {
        var conciliacao = Conciliacao.builder()
            .transacaoOrigem("TX-002")
            .valor(new BigDecimal("100.00"))
            .build();

        var salvo = Conciliacao.builder().id("xyz").status(StatusConciliacao.CONCILIADO).build();
        var response = ConciliacaoResponse.builder()
            .id("xyz").status(StatusConciliacao.CONCILIADO).build();

        when(fraudeDetectionService.avaliar(any())).thenReturn(StatusConciliacao.CONCILIADO);
        when(repository.save(any())).thenReturn(salvo);
        when(mapper.toResponse(salvo)).thenReturn(response);

        var resultado = service.salvar(conciliacao);

        assertThat(resultado.getStatus()).isEqualTo(StatusConciliacao.CONCILIADO);
        verify(eventProducer).publicarConciliado(response);
    }
}
