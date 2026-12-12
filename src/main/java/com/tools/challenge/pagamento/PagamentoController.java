package com.tools.challenge.pagamento;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {

    private final PagamentoService service;

    public PagamentoController(PagamentoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoDTO pagar(@RequestBody @Valid PagamentoDTO pagamento) {
        return new PagamentoDTO(service.pagar(pagamento.transacao()));
    }

    @PostMapping("/{id}/estorno")
    public PagamentoDTO estornar(@PathVariable String id) {
        return new PagamentoDTO(service.estornar(id));
    }

    @GetMapping
    public List<PagamentoDTO> buscarTodos() {
        return service.buscarTodas().stream().map(PagamentoDTO::new).toList();
    }

    @GetMapping("/{id}")
    public PagamentoDTO buscarPorId(@PathVariable String id) {
        return new PagamentoDTO(service.buscarPorId(id));
    }
}
