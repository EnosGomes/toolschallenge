package com.tools.challenge.pagamento;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PagamentoControllerTest {

    private static final String PAGAMENTO = """
            {
              "transacao": {
                "cartao": "4444********1234",
                "id": "100023568900001",
                "descricao": {
                  "valor": "500.50",
                  "dataHora": "01/05/2021 18:30:00",
                  "estabelecimento": "PetShop Mundo cão"
                },
                "formaPagamento": {
                  "tipo": "PARCELADO LOJA",
                  "parcelas": "3"
                }
              }
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveRealizarPagamento() throws Exception {
        pagar(PAGAMENTO)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transacao.cartao").value("4444********1234"))
                .andExpect(jsonPath("$.transacao.id").value("100023568900001"))
                .andExpect(jsonPath("$.transacao.descricao.valor").value("500.50"))
                .andExpect(jsonPath("$.transacao.descricao.dataHora").value("01/05/2021 18:30:00"))
                .andExpect(jsonPath("$.transacao.descricao.estabelecimento").value("PetShop Mundo cão"))
                .andExpect(jsonPath("$.transacao.descricao.nsu").isString())
                .andExpect(jsonPath("$.transacao.descricao.codigoAutorizacao").isString())
                .andExpect(jsonPath("$.transacao.descricao.status").value("AUTORIZADO"))
                .andExpect(jsonPath("$.transacao.formaPagamento.tipo").value("PARCELADO LOJA"))
                .andExpect(jsonPath("$.transacao.formaPagamento.parcelas").value("3"));
    }

    @Test
    void deveRetornarConflitoParaIdRepetido() throws Exception {
        pagar(PAGAMENTO).andExpect(status().isCreated());

        pagar(PAGAMENTO).andExpect(status().isConflict());
    }

    @Test
    void deveRetornarBadRequestParaSolicitacaoInvalida() throws Exception {
        pagar(PAGAMENTO.replace("\"cartao\": \"4444********1234\",", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarBadRequestParaTipoDePagamentoInvalido() throws Exception {
        pagar(PAGAMENTO.replace("PARCELADO LOJA", "BOLETO"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveConsultarTodosEPorId() throws Exception {
        pagar(PAGAMENTO);

        mockMvc.perform(get("/pagamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].transacao.id").value("100023568900001"));

        mockMvc.perform(get("/pagamentos/100023568900001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacao.descricao.status").value("AUTORIZADO"));
    }

    @Test
    void deveRetornarNotFoundParaIdInexistente() throws Exception {
        mockMvc.perform(get("/pagamentos/999")).andExpect(status().isNotFound());
        mockMvc.perform(post("/pagamentos/999/estorno")).andExpect(status().isNotFound());
    }

    @Test
    void deveEstornarPagamento() throws Exception {
        pagar(PAGAMENTO);

        mockMvc.perform(post("/pagamentos/100023568900001/estorno"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transacao.id").value("100023568900001"))
                .andExpect(jsonPath("$.transacao.descricao.status").value("CANCELADO"));

        mockMvc.perform(post("/pagamentos/100023568900001/estorno"))
                .andExpect(status().isUnprocessableContent());
    }

    private ResultActions pagar(String json) throws Exception {
        return mockMvc.perform(post("/pagamentos").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
