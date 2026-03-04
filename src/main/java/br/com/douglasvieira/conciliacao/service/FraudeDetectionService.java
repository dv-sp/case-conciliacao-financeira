package br.com.douglasvieira.conciliacao.service;

import br.com.douglasvieira.conciliacao.domain.Conciliacao;
import br.com.douglasvieira.conciliacao.enums.StatusConciliacao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Serviço de detecção de fraudes e anomalias.
 *
 * Em produção, este componente seria substituído por uma chamada ao
 * Motor VerteIA (API externa de ML), que retorna um score de 0.0 a 1.0.
 * O threshold de 0.85 foi definido como padrão para revisão humana,
 * e 0.95 para alerta direto de fraude.
 *
 * Padrões detectados:
 *  - Valor acima de R$ 50.000 sem histórico → revisão humana
 *  - Valor acima de R$ 500.000 → alerta de fraude
 *  - Score do motor IA < 0.85 → revisão humana
 *  - Score do motor IA < 0.50 → alerta de fraude
 */
@Slf4j
@Service
public class FraudeDetectionService {

    private static final BigDecimal LIMITE_REVISAO = new BigDecimal("50000.00");
    private static final BigDecimal LIMITE_FRAUDE = new BigDecimal("500000.00");
    private static final double THRESHOLD_REVISAO = 0.85;
    private static final double THRESHOLD_FRAUDE = 0.50;

    /**
     * Avalia uma conciliação e retorna o status calculado pelo motor de IA.
     * Score simulado — em produção, invocar API do Motor VerteIA.
     */
    public StatusConciliacao avaliar(Conciliacao conciliacao) {
        double score = calcularScore(conciliacao);
        log.info("Score IA calculado para transacaoOrigem={} score={}",
            conciliacao.getTransacaoOrigem(), score);

        if (score < THRESHOLD_FRAUDE ||
            conciliacao.getValor().compareTo(LIMITE_FRAUDE) > 0) {
            log.warn("ALERTA DE FRAUDE detectado para id={}", conciliacao.getId());
            return StatusConciliacao.ALERTA_FRAUDE;
        }

        if (score < THRESHOLD_REVISAO ||
            conciliacao.getValor().compareTo(LIMITE_REVISAO) > 0) {
            log.info("Encaminhado para revisão humana id={}", conciliacao.getId());
            return StatusConciliacao.REVISAO_HUMANA;
        }

        return StatusConciliacao.CONCILIADO;
    }

    /**
     * Simula o score do Motor VerteIA.
     * Em produção: substituir por chamada REST/gRPC ao serviço de ML.
     */
    private double calcularScore(Conciliacao conciliacao) {
        if (conciliacao.getValor() == null) return 0.0;

        // Lógica simulada: valores altos reduzem o score
        double fatorValor = conciliacao.getValor()
            .divide(LIMITE_FRAUDE, 4, java.math.RoundingMode.HALF_UP)
            .doubleValue();

        return Math.max(0.0, 1.0 - fatorValor);
    }
}
