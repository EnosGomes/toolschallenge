package com.tools.challenge.pagamento;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum TipoPagamento {
    @JsonProperty("AVISTA") AVISTA,
    @JsonProperty("PARCELADO LOJA") PARCELADO_LOJA,
    @JsonProperty("PARCELADO EMISSOR") PARCELADO_EMISSOR
}
