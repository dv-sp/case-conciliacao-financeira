package br.com.douglasvieira.conciliacao.service;

import br.com.douglasvieira.conciliacao.dto.ConciliacaoResponse;
import br.com.douglasvieira.conciliacao.enums.StatusConciliacao;
import br.com.douglasvieira.conciliacao.mapper.ConciliacaoMapper;
import br.com.douglasvieira.conciliacao.repository.ConciliacaoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    public Optional<ConciliacaoResponse> buscarPorId(String id) {
        log.info("Buscando conciliação id={}", id);
        return repository.findById(id)
                .map(mapper::toResponse);
    }

    public Page<ConciliacaoResponse> listar(StatusConciliacao status, Pageable pageable) {
        if (status != null) {
            return repository.findByStatus(status, pageable)
                    .map(mapper::toResponse);
        }
        return repository.findAll(pageable)
                .map(mapper::toResponse);
    }
}
