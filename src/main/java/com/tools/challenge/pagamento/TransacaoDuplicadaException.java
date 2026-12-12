package com.tools.challenge.pagamento;

public class TransacaoDuplicadaException extends RuntimeException {

    public TransacaoDuplicadaException(String id) {
        super("Já existe uma transação com o id: " + id);
    }
}
