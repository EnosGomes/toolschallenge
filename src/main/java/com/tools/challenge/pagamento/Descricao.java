package com.tools.challenge.pagamento;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Os campos nsu, codigoAutorizacao e status são gerados pela API e ignorados na solicitação.
 */
public record Descricao(
        @NotNull @Positive @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal valor,
        @NotNull @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss") LocalDateTime dataHora,
        @NotBlank String estabelecimento,
        String nsu,
        String codigoAutorizacao,
        Status status) {

    public Descricao comAutorizacao(String nsu, String codigoAutorizacao, Status status) {
        return new Descricao(valor, dataHora, estabelecimento, nsu, codigoAutorizacao, status);
    }

    public Descricao comStatus(Status status) {
        return new Descricao(valor, dataHora, estabelecimento, nsu, codigoAutorizacao, status);
    }
}
