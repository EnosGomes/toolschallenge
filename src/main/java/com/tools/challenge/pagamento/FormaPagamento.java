package com.tools.challenge.pagamento;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FormaPagamento(
        @NotNull TipoPagamento tipo,
        @NotNull @Positive @JsonFormat(shape = JsonFormat.Shape.STRING) Integer parcelas) {
}
