package br.com.douglasvieira.conciliacao.controller;

import br.com.douglasvieira.conciliacao.domain.Conciliacao;
import br.com.douglasvieira.conciliacao.dto.ConciliacaoResponse;
import br.com.douglasvieira.conciliacao.dto.ErrorResponse;
import br.com.douglasvieira.conciliacao.enums.StatusConciliacao;
import br.com.douglasvieira.conciliacao.service.ConciliacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/conciliacoes")
@RequiredArgsConstructor
@Tag(name = "Conciliações", description = "Consulta e gestão de conciliações financeiras")
@SecurityRequirement(name = "bearerAuth")
public class ConciliacaoController {

    private final ConciliacaoService conciliacaoService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_conciliacao:read')")
    @Operation(summary = "Busca conciliação por ID",
        responses = {
            @ApiResponse(responseCode = "200", description = "Conciliação encontrada"),
            @ApiResponse(responseCode = "404", description = "Não encontrada",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado")
        })
    public ResponseEntity<ConciliacaoResponse> buscarPorId(@PathVariable String id) {
        return ResponseEntity.ok(conciliacaoService.buscarPorId(id));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SCOPE_conciliacao:read')")
    @Operation(summary = "Lista conciliações com paginação e filtro por status")
    public ResponseEntity<Page<ConciliacaoResponse>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) StatusConciliacao status) {
        return ResponseEntity.ok(
            conciliacaoService.listar(status, PageRequest.of(page, size))
        );
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_conciliacao:write')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra nova conciliação e aciona motor IA")
    public ResponseEntity<ConciliacaoResponse> criar(
            @RequestBody @Valid ConciliacaoRequest request) {
        var conciliacao = Conciliacao.builder()
            .transacaoOrigem(request.transacaoOrigem())
            .valor(request.valor())
            .build();
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(conciliacaoService.salvar(conciliacao));
    }

    // Record para request — valida entrada sem deixar dados inválidos chegarem ao serviço
    public record ConciliacaoRequest(
        @NotNull(message = "transacaoOrigem é obrigatório") String transacaoOrigem,
        @NotNull @Positive(message = "valor deve ser positivo") BigDecimal valor
    ) {}
}
