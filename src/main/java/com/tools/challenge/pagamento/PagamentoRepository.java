package com.tools.challenge.pagamento;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Armazenamento em memória das transações, indexadas pelo id.
 */
@Repository
public class PagamentoRepository {

    private final Map<String, Transacao> transacoes = new ConcurrentHashMap<>();

    /**
     * Salva a transação somente se o id ainda não existir.
     *
     * @return true se salvou, false se o id já estava em uso
     */
    public boolean salvarNova(Transacao transacao) {
        return transacoes.putIfAbsent(transacao.id(), transacao) == null;
    }

    public void atualizar(Transacao transacao) {
        transacoes.put(transacao.id(), transacao);
    }

    public Optional<Transacao> buscarPorId(String id) {
        return Optional.ofNullable(transacoes.get(id));
    }

    public List<Transacao> buscarTodas() {
        return List.copyOf(transacoes.values());
    }
}
