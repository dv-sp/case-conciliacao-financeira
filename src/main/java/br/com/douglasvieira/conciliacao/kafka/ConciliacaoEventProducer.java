package br.com.douglasvieira.conciliacao.kafka;

import br.com.douglasvieira.conciliacao.dto.ConciliacaoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConciliacaoEventProducer {

    private final KafkaTemplate<String, ConciliacaoResponse> kafkaTemplate;

    @Value("${kafka.topics.conciliado}")
    private String topicConciliado;

    @Value("${kafka.topics.alerta-fraude}")
    private String topicAlertaFraude;

    @Value("${kafka.topics.revisao-humana}")
    private String topicRevisaoHumana;

    public void publicarConciliado(ConciliacaoResponse conciliacao) {
        publicar(topicConciliado, conciliacao);
    }

    public void publicarAlertaFraude(ConciliacaoResponse conciliacao) {
        publicar(topicAlertaFraude, conciliacao);
    }

    public void publicarRevisaoHumana(ConciliacaoResponse conciliacao) {
        publicar(topicRevisaoHumana, conciliacao);
    }

    private void publicar(String topico, ConciliacaoResponse payload) {
        CompletableFuture<SendResult<String, ConciliacaoResponse>> future =
            kafkaTemplate.send(topico, payload.getId(), payload);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Falha ao publicar evento no tópico={} id={}: {}",
                    topico, payload.getId(), ex.getMessage());
            } else {
                log.info("Evento publicado tópico={} id={} offset={}",
                    topico, payload.getId(),
                    result.getRecordMetadata().offset());
            }
        });
    }
}
