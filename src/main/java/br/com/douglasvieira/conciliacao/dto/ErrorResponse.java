package br.com.douglasvieira.conciliacao.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ErrorResponse {

    private int status;
    private String mensagem;
    private LocalDateTime timestamp;

    public static ErrorResponse of(int status, String mensagem) {
        return ErrorResponse.builder()
            .status(status)
            .mensagem(mensagem)
            .timestamp(LocalDateTime.now())
            .build();
    }
}
