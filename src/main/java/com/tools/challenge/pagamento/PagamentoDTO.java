package com.tools.challenge.pagamento;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Envelope usado na solicitação e nas respostas: { "transacao": { ... } }.
 */
public record PagamentoDTO(@NotNull @Valid Transacao transacao) {
}
