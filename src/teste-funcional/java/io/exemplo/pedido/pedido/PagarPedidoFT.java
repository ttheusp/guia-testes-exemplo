package io.exemplo.pedido.pedido;

import static org.assertj.core.api.Assertions.assertThat;

import io.exemplo.pedido.ferramentas.json.ArquivoJson;
import io.exemplo.pedido.ferramentas.stubs.EstoqueStub;
import io.exemplo.pedido.support.FunctionalTest;
import io.exemplo.pedido.support.api.PedidoApi;
import io.exemplo.pedido.support.kafka.EventosPedido;
import io.exemplo.pedido.support.repository.PedidoTesteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@FunctionalTest
class PagarPedidoFT {

    @Autowired PedidoApi api;
    @Autowired EventosPedido eventos;
    @Autowired PedidoTesteRepository pedidos;
    EstoqueStub estoque = EstoqueStub.instancia();

    @Test
    void devePagarPedido_quandoPagamentoConfirmado() {
        // dado
        var id = criarPedido();

        // quando
        eventos.publicarPagamentoConfirmado("evento-1", id);

        // então
        api.aguardarStatus(id, "PAGO");
        assertThat(pedidos.findById(id).orElseThrow().status()).isEqualTo("PAGO");
    }

    @Test
    void deveIgnorarPagamento_quandoEventoRepetido() {
        // dado: pagamento processado e, depois, pedido cancelado
        var id = criarPedido();
        eventos.publicarPagamentoConfirmado("evento-1", id);
        api.aguardarStatus(id, "PAGO");
        pedidos.alterarStatus(id, "CANCELADO");

        // quando: o mesmo evento chega de novo, seguido de outro
        var seguinte = criarPedido();
        eventos.publicarPagamentoConfirmado("evento-1", id);
        eventos.publicarPagamentoConfirmado("evento-2", seguinte);

        // então: quando o seguinte termina, o repetido já passou, e não teve efeito
        api.aguardarStatus(seguinte, "PAGO");
        assertThat(pedidos.findById(id).orElseThrow().status()).isEqualTo("CANCELADO");
    }

    private String criarPedido() {
        estoque.comDisponibilidade("SKU-1", 10);
        var corpo = ArquivoJson.de("json/requisicoes/criar-pedido.json")
            .com("$.itens[0].sku", "SKU-1")
            .texto();
        return api.criar(corpo).then().statusCode(201).extract().path("id");
    }
}
