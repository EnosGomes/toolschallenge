package com.tools.challenge.pagamento;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record Transacao(
        @NotBlank String cartao,
        @NotBlank String id,
        @NotNull @Valid Descricao descricao,
        @NotNull @Valid FormaPagamento formaPagamento) {

    public Transacao comDescricao(Descricao descricao) {
        return new Transacao(cartao, id, descricao, formaPagamento);
    }
}
