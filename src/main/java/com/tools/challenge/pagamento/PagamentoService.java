package com.tools.challenge.pagamento;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PagamentoService {

    private final PagamentoRepository repository;

    public PagamentoService(PagamentoRepository repository) {
        this.repository = repository;
    }

    public Transacao pagar(Transacao solicitacao) {
        Descricao descricao = solicitacao.descricao()
                .comAutorizacao(gerarNumero(10), gerarNumero(9), Status.AUTORIZADO);
        Transacao transacao = solicitacao.comDescricao(descricao);

        if (!repository.salvarNova(transacao)) {
            throw new TransacaoDuplicadaException(transacao.id());
        }
        return transacao;
    }

    public synchronized Transacao estornar(String id) {
        Transacao transacao = buscarPorId(id);
        Status status = transacao.descricao().status();
        if (status != Status.AUTORIZADO) {
            throw new EstornoNaoPermitidoException(id, status);
        }

        Transacao estornada = transacao.comDescricao(transacao.descricao().comStatus(Status.CANCELADO));
        repository.atualizar(estornada);
        return estornada;
    }

    public Transacao buscarPorId(String id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new TransacaoNaoEncontradaException(id));
    }

    public List<Transacao> buscarTodas() {
        return repository.buscarTodas();
    }

    private static String gerarNumero(int digitos) {
        StringBuilder numero = new StringBuilder(digitos);
        for (int i = 0; i < digitos; i++) {
            numero.append(ThreadLocalRandom.current().nextInt(10));
        }
        return numero.toString();
    }
}
