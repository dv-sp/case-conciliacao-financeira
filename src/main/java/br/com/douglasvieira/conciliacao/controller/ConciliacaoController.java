package br.com.douglasvieira.conciliacao.controller;

import br.com.douglasvieira.conciliacao.dto.ConciliacaoResponse;
import br.com.douglasvieira.conciliacao.enums.StatusConciliacao;
import br.com.douglasvieira.conciliacao.service.ConciliacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/conciliacoes")
@RequiredArgsConstructor
public class ConciliacaoController {

    private final ConciliacaoService conciliacaoService;

    @GetMapping("/{id}")
    public ResponseEntity<ConciliacaoResponse> buscarPorId(@PathVariable String id) {
        return conciliacaoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<ConciliacaoResponse>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) StatusConciliacao status) {
        return ResponseEntity.ok(
                conciliacaoService.listar(status, PageRequest.of(page, size))
        );
    }
}
