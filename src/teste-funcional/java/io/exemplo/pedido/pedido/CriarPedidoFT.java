package io.exemplo.pedido.pedido;

import static io.exemplo.pedido.support.api.CriarPedidoPayload.pedidoComItem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

import io.exemplo.pedido.ferramentas.stubs.EstoqueStub;
import io.exemplo.pedido.support.FunctionalTest;
import io.exemplo.pedido.support.api.PedidoApi;
import io.exemplo.pedido.support.kafka.EventosPedido;
import io.exemplo.pedido.support.repository.PedidoTesteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@FunctionalTest
class CriarPedidoFT {

    @Autowired PedidoApi api;
    @Autowired EventosPedido eventos;
    @Autowired PedidoTesteRepository pedidos;
    EstoqueStub estoque = EstoqueStub.instancia();

    @Test
    void deveCriarPedido_quandoHaEstoqueDisponivel() {
        // dado
        estoque.comDisponibilidade("SKU-1", 10);

        // quando
        String id = api.criar(pedidoComItem("SKU-1", 2))
            .then().statusCode(201)
            .extract().path("id");

        // então: resposta
        api.buscar(id).then().statusCode(200)
            .body("status", equalTo("PENDENTE"))
            .body("itens[0].sku", equalTo("SKU-1"));

        // então: persistência, incluindo auditoria
        var gravado = pedidos.findById(id).orElseThrow();
        assertThat(gravado.clienteId()).isEqualTo("cliente-ft");
        assertThat(gravado.status()).isEqualTo("PENDENTE");
        assertThat(gravado.criadoEm()).isNotNull();

        // então: evento
        var evento = eventos.aguardarPedidoCriado(id);
        assertThat(evento.path("clienteId").asText()).isEqualTo("cliente-ft");
    }

    @Test
    void deveRetornar503_quandoServicoDeEstoqueIndisponivel() {
        // dado
        estoque.indisponivel();

        // quando / então
        api.criar(pedidoComItem("SKU-1", 2)).then().statusCode(503);

        // e nada foi gravado
        assertThat(pedidos.count()).isZero();
    }
}
