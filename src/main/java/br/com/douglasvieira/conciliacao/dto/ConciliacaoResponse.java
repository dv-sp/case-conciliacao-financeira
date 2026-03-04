package br.com.douglasvieira.conciliacao.dto;

import br.com.douglasvieira.conciliacao.enums.StatusConciliacao;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ConciliacaoResponse {

    private String id;
    private String transacaoOrigem;
    private BigDecimal valor;
    private StatusConciliacao status;
    private LocalDateTime dataConciliacao;
    private String revisaoHumanaMotivo;
}
