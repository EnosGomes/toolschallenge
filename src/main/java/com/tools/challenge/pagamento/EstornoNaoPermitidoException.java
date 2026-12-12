package com.tools.challenge.pagamento;

public class EstornoNaoPermitidoException extends RuntimeException {

    public EstornoNaoPermitidoException(String id, Status status) {
        super("Transação " + id + " com status " + status + " não pode ser estornada");
    }
}
