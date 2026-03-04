package br.com.douglasvieira.conciliacao.service;

import br.com.douglasvieira.conciliacao.dto.ConciliacaoResponse;
import br.com.douglasvieira.conciliacao.enums.StatusConciliacao;
import br.com.douglasvieira.conciliacao.exception.ConciliacaoNotFoundException;
import br.com.douglasvieira.conciliacao.kafka.ConciliacaoEventProducer;
import br.com.douglasvieira.conciliacao.mapper.ConciliacaoMapper;
import br.com.douglasvieira.conciliacao.repository.ConciliacaoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConciliacaoService {

    private final ConciliacaoRepository repository;
    private final ConciliacaoMapper mapper;
    private final ConciliacaoEventProducer eventProducer;
    private final FraudeDetectionService fraudeDetectionService;

    @Cacheable(value = "conciliacoes", key = "#id")
    public ConciliacaoResponse buscarPorId(String id) {
        log.info("Cache miss — buscando no MongoDB id={}", id);
        return repository.findById(id)
            .map(mapper::toResponse)
            .orElseThrow(() -> new ConciliacaoNotFoundException(id));
    }

    public Page<ConciliacaoResponse> listar(StatusConciliacao status, Pageable pageable) {
        if (status != null) {
            return repository.findByStatus(status, pageable)
                .map(mapper::toResponse);
        }
        return repository.findAll(pageable)
            .map(mapper::toResponse);
    }

    @CacheEvict(value = "conciliacoes", key = "#result.id")
    public ConciliacaoResponse salvar(br.com.douglasvieira.conciliacao.domain.Conciliacao conciliacao) {
        var status = fraudeDetectionService.avaliar(conciliacao);
        conciliacao.setStatus(status);
        conciliacao.setDataConciliacao(java.time.LocalDateTime.now());

        var salvo = repository.save(conciliacao);
        var response = mapper.toResponse(salvo);

        // Publica evento Kafka conforme status definido pelo motor IA
        switch (status) {
            case CONCILIADO -> eventProducer.publicarConciliado(response);
            case ALERTA_FRAUDE -> eventProducer.publicarAlertaFraude(response);
            case REVISAO_HUMANA -> eventProducer.publicarRevisaoHumana(response);
        }

        return response;
    }
}
