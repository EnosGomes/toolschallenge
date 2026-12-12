package com.tools.challenge.pagamento;

public class TransacaoNaoEncontradaException extends RuntimeException {

    public TransacaoNaoEncontradaException(String id) {
        super("Transação não encontrada: " + id);
    }
}
