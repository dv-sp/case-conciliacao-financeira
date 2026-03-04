package br.com.douglasvieira.conciliacao.domain;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import br.com.douglasvieira.conciliacao.enums.StatusConciliacao;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Document(collection = "conciliacoes")
@CompoundIndex(def = "{'status': 1, 'dataConciliacao': -1}")
public class Conciliacao {
    @Id
    private String id;
    private String transacaoOrigem;
    private BigDecimal valor;
    private StatusConciliacao status;
    private LocalDateTime dataConciliacao;
    private String revisaoHumanaMotivo;
}
