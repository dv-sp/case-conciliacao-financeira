package br.com.douglasvieira.conciliacao.mapper;

import br.com.douglasvieira.conciliacao.domain.Conciliacao;
import br.com.douglasvieira.conciliacao.dto.ConciliacaoResponse;
import org.springframework.stereotype.Component;

@Component
public class ConciliacaoMapper {

    public ConciliacaoResponse toResponse(Conciliacao entity) {
        if (entity == null) {
            return null;
        }
        return ConciliacaoResponse.builder()
                .id(entity.getId())
                .transacaoOrigem(entity.getTransacaoOrigem())
                .valor(entity.getValor())
                .status(entity.getStatus())
                .dataConciliacao(entity.getDataConciliacao())
                .revisaoHumanaMotivo(entity.getRevisaoHumanaMotivo())
                .build();
    }
}
