package io.exemplo.pedido.kafka.impl;

import static io.exemplo.pedido.ferramentas.kafka.ProdutorDeTeste.publicar;
import static io.exemplo.pedido.fixtures.builders.PedidoBuilder.umPedido;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import io.exemplo.pedido.model.enums.Status;
import io.exemplo.pedido.repository.PedidoRepository;
import io.exemplo.pedido.support.IntegrationTest;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

@IntegrationTest
class PagamentoListenerIT {

    @Value("${spring.embedded.kafka.brokers}") String brokers;
    @Autowired PedidoRepository pedidos;

    @Test
    void devePagarPedido_quandoPagamentoConfirmado() {
        // dado
        var id = pedidos.save(umPedido().build()).getId();

        // quando
        confirmarPagamento("evento-1", id);

        // então
        aguardarStatus(id, Status.PAGO);
    }

    @Test
    void deveIgnorarEvento_quandoJaProcessado() {
        // dado: evento processado e, depois, pedido cancelado
        var id = pedidos.save(umPedido().build()).getId();
        confirmarPagamento("evento-1", id);
        aguardarStatus(id, Status.PAGO);
        pedidos.save(pedidos.findById(id).orElseThrow().toBuilder().status(Status.CANCELADO).build());

        // quando: o mesmo evento chega de novo, seguido de outro
        var seguinte = pedidos.save(umPedido().build()).getId();
        confirmarPagamento("evento-1", id);
        confirmarPagamento("evento-2", seguinte);

        // então: quando o seguinte termina, o repetido já passou, e não teve efeito
        aguardarStatus(seguinte, Status.PAGO);
        assertThat(pedidos.findById(id).orElseThrow().getStatus()).isEqualTo(Status.CANCELADO);
    }

    private void confirmarPagamento(String eventoId, String pedidoId) {
        publicar(brokers, "pagamento-confirmado", pedidoId, """
            {"eventoId": "%s", "pedidoId": "%s"}
            """.formatted(eventoId, pedidoId));
    }

    private void aguardarStatus(String id, Status status) {
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
            assertThat(pedidos.findById(id).orElseThrow().getStatus()).isEqualTo(status));
    }
}
