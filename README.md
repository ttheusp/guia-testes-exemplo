# Pedido: projeto de exemplo do guia de testes

Este projeto simula um **serviço de pedidos** pequeno. Ele não é um produto: existe para mostrar, com código que roda, os testes que o guia de testes propõe.

O domínio é fictício e simples de propósito, mas passa pelas integrações do nosso dia a dia: API REST, MongoDB, Kafka, Redis, chamada HTTP a outro serviço e tarefa agendada.

## O que o serviço faz

| Funcionalidade | Como começa | Resultado |
|---|---|---|
| Criar pedido | `POST /pedidos` | Consulta o estoque, grava o pedido como `PENDENTE` e publica `pedido-criado` |
| Consultar pedido | `GET /pedidos/{id}` | Devolve o pedido, ou 404 |
| Pagar pedido | Evento `pagamento-confirmado` | Muda o pedido para `PAGO`, uma vez por evento |
| Cancelar expirados | Agendamento, a cada 1 segundo | Muda para `CANCELADO` os `PENDENTE` com prazo vencido |

```mermaid
flowchart LR
    Cliente -->|POST e GET /pedidos| Pedido[Serviço de pedidos]
    Pedido -->|GET /estoque/sku| Estoque[Serviço de estoque]
    Pedido -->|pedidos| Mongo[(MongoDB)]
    Pedido -->|eventos já processados| Redis[(Redis)]
    Pedido -->|publica| Criado[[pedido-criado]]
    Pagamento[[pagamento-confirmado]] -->|consome| Pedido
```

O serviço de estoque e quem publica o pagamento não existem aqui. Nos testes, eles são simulados.

### Status do pedido

```mermaid
stateDiagram-v2
    [*] --> PENDENTE: pedido criado
    PENDENTE --> PAGO: pagamento confirmado
    PENDENTE --> CANCELADO: passou 1 dia sem pagamento
```

## Fluxos

### Criar pedido

```mermaid
sequenceDiagram
    participant C as Cliente
    participant P as Serviço de pedidos
    participant E as Estoque
    participant M as MongoDB
    participant K as Kafka
    C->>P: POST /pedidos
    P->>P: valida a requisição
    loop para cada item
        P->>E: GET /estoque/sku
        E-->>P: quantidade disponível
    end
    P->>M: grava PENDENTE, com prazo de 1 dia
    P->>K: publica pedido-criado
    P-->>C: 201 com o pedido
```

O evento `pedido-criado` só é publicado **depois** que o pedido é gravado. Nos erros abaixo, nada é gravado nem publicado:

| Situação | Resposta |
|---|---|
| Requisição inválida, como um pedido sem itens | 400 |
| O estoque não conhece o produto | 404 |
| Quantidade maior que a disponível | 422 |
| Estoque com erro ou sem resposta em 500 ms | 503 |

### Pagar pedido

```mermaid
sequenceDiagram
    participant K as Kafka
    participant P as Serviço de pedidos
    participant R as Redis
    participant M as MongoDB
    K->>P: pagamento-confirmado
    P->>R: registra o eventoId, por 1 hora
    alt primeira vez
        P->>M: muda o pedido para PAGO
    else evento repetido
        P->>P: ignora
    end
```

O Kafka pode entregar a mesma mensagem mais de uma vez. O registro no Redis evita que ela seja processada de novo.

### Cancelar expirados

A cada segundo, o agendamento muda para `CANCELADO` todos os pedidos `PENDENTE` com prazo vencido, em uma única atualização no MongoDB. Nenhum evento é publicado.

### Eventos

| Tópico | Direção | Quando | Conteúdo |
|---|---|---|---|
| `pedido-criado` | Publicado | Depois de gravar um pedido novo | `{"pedidoId": "123", "clienteId": "cliente-1"}` |
| `pagamento-confirmado` | Consumido | Quando um pagamento é confirmado | `{"eventoId": "evento-1", "pedidoId": "123"}` |

## Stack

- **Aplicação:** Java 21, Spring Boot 3.5, MongoDB, Kafka, Redis, MapStruct e Lombok
- **Build:** Gradle (Groovy) e JaCoCo
- **Testes:** JUnit 5, Mockito, AssertJ, JSONAssert, REST Assured e Awaitility
- **Infraestrutura dos testes:** MongoDB (Flapdoodle), Kafka e Redis embarcados, e WireMock no lugar do estoque

## Como rodar os testes

Você precisa do JDK 21. **Não precisa de Docker**: MongoDB, Kafka, Redis e o estoque simulado sobem junto com os testes.

```bash
./gradlew check            # as três suítes
./gradlew test             # só os unitários
./gradlew testeIntegrado
./gradlew testeFuncional
./gradlew testeFuncional --tests '*CriarPedidoFT'   # uma classe
./gradlew check jacocoTestReport                    # com relatório de cobertura
```

No Windows, use `.\gradlew.bat`. A primeira execução demora mais, porque baixa as dependências e o MongoDB.

## Os testes

| Suíte | O que verifica aqui | O que é real |
|---|---|---|
| **Unitária**<br>`src/teste-unitario` | Regras do serviço: status inicial, prazo e recusa por falta de estoque | Só a classe testada e o mapper. O resto é mock |
| **Integrada**<br>`src/teste-integrado` | Cada ponto de integração: contrato da API e dos eventos, consultas e formato no MongoDB, Redis, listener e cliente do estoque | Spring e a infraestrutura embarcada. Nos testes de controller, o service é mock |
| **Funcional**<br>`src/teste-funcional` | O fluxo completo, visto de fora: chama a API ou publica um evento e confere resposta, banco e evento | Aplicação inteira. Só o estoque é simulado |

### Onde cada fluxo é testado

| Fluxo | Unitário | Integrado | Funcional |
|---|---|---|---|
| Criar pedido | `PedidoServiceImplTest` | `PedidoControllerIT`, `EstoqueClientImplIT`, `PedidoDocumentoIT`, `PedidoProducerImplIT` | `CriarPedidoFT` |
| Consultar pedido | | `PedidoControllerIT` | `CriarPedidoFT` |
| Pagar pedido | | `PagamentoListenerIT`, `EventoProcessadoRepositoryIT` | `PagarPedidoFT` |
| Cancelar expirados | `PedidoSchedulerTest` | `PedidoRepositoryCustomImplIT` | |

### Exemplos para abrir direto

| Quero ver um teste | Exemplo | O que observar |
|---|---|---|
| **Unitário** | [`PedidoServiceImplTest`](src/teste-unitario/java/io/exemplo/pedido/service/impl/PedidoServiceImplTest.java) | Regra de negócio com mocks e relógio fixo |
| **Integrado: contrato da API** | [`PedidoControllerIT`](src/teste-integrado/java/io/exemplo/pedido/controller/PedidoControllerIT.java) | JSON literal da requisição e da resposta, e os erros 400, 404 e 422 |
| **Integrado: MongoDB** | [`PedidoRepositoryCustomImplIT`](src/teste-integrado/java/io/exemplo/pedido/repository/PedidoRepositoryCustomImplIT.java) | Consulta e atualização em um MongoDB de verdade |
| **Integrado: Redis** | [`EventoProcessadoRepositoryIT`](src/teste-integrado/java/io/exemplo/pedido/repository/EventoProcessadoRepositoryIT.java) | Evento repetido e prazo de expiração da chave |
| **Integrado: WireMock** | [`EstoqueClientImplIT`](src/teste-integrado/java/io/exemplo/pedido/client/impl/EstoqueClientImplIT.java) | Estoque com sucesso, 404, erro 500 e lentidão |
| **Integrado: Kafka** | [`PagamentoListenerIT`](src/teste-integrado/java/io/exemplo/pedido/kafka/impl/PagamentoListenerIT.java) | Consumo do evento e proteção contra repetição |
| **Funcional** | [`CriarPedidoFT`](src/teste-funcional/java/io/exemplo/pedido/pedido/CriarPedidoFT.java) | Fluxo inteiro: resposta, banco e evento |
| **Com arquivo JSON: requisição** | [`PagarPedidoFT`](src/teste-funcional/java/io/exemplo/pedido/pedido/PagarPedidoFT.java) | Usa [`criar-pedido.json`](src/teste-fixtures/resources/json/requisicoes/criar-pedido.json) e troca só o SKU |
| **Com arquivo JSON: contrato de evento** | [`PedidoProducerImplIT`](src/teste-integrado/java/io/exemplo/pedido/kafka/impl/PedidoProducerImplIT.java) | Compara o evento publicado com [`pedido-criado.json`](src/teste-fixtures/resources/json/eventos/pedido-criado.json) |

**Por onde começar:** abra o funcional, que mostra o fluxo inteiro. Depois, o unitário, com as regras, e o de contrato da API.

O agendamento fica desligado nos testes integrados e funcionais, para não mudar pedidos no meio de outro teste.

`src/test` tem um único teste, `TesteAntigoTest`. Ele representa os testes que um serviço já tinha antes de adotar a estrutura e mostra que eles continuam rodando.

## Ferramentas de apoio

**`src/teste-ferramentas`**, usadas pelas suítes integrada e funcional:

| Ferramenta | Para que serve |
|---|---|
| `InfraInitializer` e `RedisEmbarcado` | Sobem o Redis e informam à aplicação os endereços dele e dos stubs |
| `LimpezaDeDados` | Limpa MongoDB, Redis e stubs antes de cada teste. Depois, falha se houve chamada HTTP sem stub |
| `EstoqueStub` | Simula o estoque: disponível, não encontrado, com erro ou lento |
| `ProdutorDeTeste` e `ConsumidorDeTeste` | Publicam um evento ou esperam por ele no Kafka |
| `ArquivoJson` | Lê um JSON de arquivo e troca só os campos que importam para o cenário |

**`src/teste-fixtures`**, com os dados de teste:

- Builders com valores válidos, como `umPedido()` e `umPedidoRequest()`. O teste muda só o que importa para ele.
- JSONs de requisições, respostas e eventos, em `resources/json`.

**`support`**, dentro das suítes integrada e funcional:

- Integrada: `@ControllerTest`, `@MongoRepositoryTest` e `@IntegrationTest` configuram cada tipo de teste.
- Funcional: `@FunctionalTest` configura a suíte, e `PedidoApi`, `EventosPedido` e `PedidoTesteRepository` acessam API, eventos e banco.

A suíte funcional **não usa classes de produção**, e o Gradle garante isso: importar uma delas não compila. Assim, renomear um campo da API por engano quebra o teste.

Códigos como `FUN-09`, nos comentários do código, são regras do guia de testes.

## O que é simplificado

As simplificações abaixo são **propositais**: o foco do projeto são os testes, e o código de produção ficou pequeno para não desviar a atenção deles. Um serviço real precisa tratar estes pontos, então **não os copie:**

- **Pagamento sem conferir o status:** um evento novo muda para `PAGO` até um pedido já cancelado.
- **Evento registrado antes do processamento:** se o pagamento falhar depois do registro no Redis, a nova tentativa é ignorada, e o pagamento se perde.
- **Gravação e publicação separadas:** se o Kafka falhar depois da gravação, o pedido existe, mas o evento `pedido-criado` não sai.
