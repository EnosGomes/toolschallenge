package com.tools.challenge.pagamento;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PagamentoServiceTest {

    private PagamentoService service;

    @BeforeEach
    void setUp() {
        service = new PagamentoService(new PagamentoRepository());
    }

    @Test
    void pagamentoDeveSerAutorizadoComNsuECodigoDeAutorizacao() {
        Transacao transacao = service.pagar(transacao("1"));

        assertThat(transacao.descricao().status()).isEqualTo(Status.AUTORIZADO);
        assertThat(transacao.descricao().nsu()).matches("\\d{10}");
        assertThat(transacao.descricao().codigoAutorizacao()).matches("\\d{9}");
    }

    @Test
    void naoDevePermitirTransacaoComIdRepetido() {
        service.pagar(transacao("1"));

        assertThatThrownBy(() -> service.pagar(transacao("1")))
                .isInstanceOf(TransacaoDuplicadaException.class);
    }

    @Test
    void estornoDeveCancelarATransacao() {
        Transacao paga = service.pagar(transacao("1"));

        Transacao estornada = service.estornar("1");

        assertThat(estornada.descricao().status()).isEqualTo(Status.CANCELADO);
        assertThat(estornada.descricao().nsu()).isEqualTo(paga.descricao().nsu());
        assertThat(service.buscarPorId("1").descricao().status()).isEqualTo(Status.CANCELADO);
    }

    @Test
    void naoDeveEstornarTransacaoJaCancelada() {
        service.pagar(transacao("1"));
        service.estornar("1");

        assertThatThrownBy(() -> service.estornar("1"))
                .isInstanceOf(EstornoNaoPermitidoException.class);
    }

    @Test
    void estornoDeTransacaoInexistenteDeveFalhar() {
        assertThatThrownBy(() -> service.estornar("999"))
                .isInstanceOf(TransacaoNaoEncontradaException.class);
    }

    @Test
    void consultaDeveRetornarTodasAsTransacoes() {
        service.pagar(transacao("1"));
        service.pagar(transacao("2"));

        assertThat(service.buscarTodas()).extracting(Transacao::id).containsExactlyInAnyOrder("1", "2");
    }

    private static Transacao transacao(String id) {
        return new Transacao(
                "4444********1234",
                id,
                new Descricao(new BigDecimal("500.50"), LocalDateTime.of(2021, 5, 1, 18, 30),
                        "PetShop Mundo cão", null, null, null),
                new FormaPagamento(TipoPagamento.AVISTA, 1));
    }
}
