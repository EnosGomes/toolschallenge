# ToolsChallenge — API de Pagamentos

API REST de pagamentos com cartão de crédito, com as operações de **pagamento**, **estorno** e **consulta**, conforme o desafio Tools Java Challenge.

## Tecnologias

- Java 21
- Spring Boot 4 (Web MVC + Bean Validation)
- JUnit 5, AssertJ e MockMvc
- Maven (wrapper incluído)

As transações ficam armazenadas em memória, portanto são perdidas ao reiniciar a aplicação.

## Como executar

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`.

## Como testar

```bash
./mvnw test
```

## Collection Postman / Insomnia

O arquivo [`postman/ToolsChallenge.postman_collection.json`](postman/ToolsChallenge.postman_collection.json) traz todas as requisições prontas. Basta importá-lo no Postman ou no Insomnia. As variáveis `baseUrl` e `transacaoId` ficam na própria collection.

## Endpoints

| Operação          | Método | URL                          | Sucesso         |
|-------------------|--------|------------------------------|-----------------|
| Pagamento         | POST   | `/pagamentos`                | `201 Created`   |
| Estorno           | POST   | `/pagamentos/{id}/estorno`   | `200 OK`        |
| Consulta (todos)  | GET    | `/pagamentos`                | `200 OK`        |
| Consulta (por ID) | GET    | `/pagamentos/{id}`           | `200 OK`        |

### Pagamento

```bash
curl -X POST http://localhost:8080/pagamentos \
  -H "Content-Type: application/json" \
  -d '{
    "transacao": {
      "cartao": "4444********1234",
      "id": "100023568900001",
      "descricao": {
        "valor": "500.50",
        "dataHora": "01/05/2021 18:30:00",
        "estabelecimento": "PetShop Mundo cão"
      },
      "formaPagamento": {
        "tipo": "AVISTA",
        "parcelas": "1"
      }
    }
  }'
```

Resposta:

```json
{
  "transacao": {
    "cartao": "4444********1234",
    "id": "100023568900001",
    "descricao": {
      "valor": "500.50",
      "dataHora": "01/05/2021 18:30:00",
      "estabelecimento": "PetShop Mundo cão",
      "nsu": "1234567890",
      "codigoAutorizacao": "147258369",
      "status": "AUTORIZADO"
    },
    "formaPagamento": {
      "tipo": "AVISTA",
      "parcelas": "1"
    }
  }
}
```

### Estorno

```bash
curl -X POST http://localhost:8080/pagamentos/100023568900001/estorno
```

Retorna a mesma transação com `"status": "CANCELADO"`.

### Consulta

```bash
curl http://localhost:8080/pagamentos
curl http://localhost:8080/pagamentos/100023568900001
```

## Regras

- O `id` da transação deve ser único.
- `formaPagamento.tipo` aceita `AVISTA`, `PARCELADO LOJA` e `PARCELADO EMISSOR`.
- `nsu`, `codigoAutorizacao` e `status` são gerados pela API.
- O desafio não define critério de recusa, então todo pagamento válido é `AUTORIZADO`. O status `NEGADO` existe no modelo.
- Só transações `AUTORIZADO` podem ser estornadas.

## Erros

Os erros seguem o padrão Problem Details (RFC 9457).

| Situação                                   | Status                      |
|--------------------------------------------|-----------------------------|
| JSON inválido ou campo obrigatório ausente | `400 Bad Request`           |
| Transação não encontrada                   | `404 Not Found`             |
| `id` de transação já existente             | `409 Conflict`              |
| Estorno de transação não autorizada        | `422 Unprocessable Content` |
