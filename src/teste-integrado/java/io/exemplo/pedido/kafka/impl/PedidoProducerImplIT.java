package io.exemplo.pedido.kafka.impl;

import static io.exemplo.pedido.ferramentas.kafka.ConsumidorDeTeste.aguardarEvento;
import static io.exemplo.pedido.fixtures.builders.PedidoBuilder.umPedido;

import io.exemplo.pedido.ferramentas.json.ArquivoJson;
import io.exemplo.pedido.kafka.PedidoProducer;
import io.exemplo.pedido.support.IntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

@IntegrationTest
class PedidoProducerImplIT {

    @Value("${spring.embedded.kafka.brokers}") String brokers;
    @Autowired PedidoProducer producer;

    @Test
    void devePublicarEvento_quandoPedidoCriado() throws Exception {
        // dado
        var id = UUID.randomUUID().toString();

        // quando
        producer.pedidoCriado(umPedido().id(id).clienteId("cliente-1").build());

        // então
        var evento = aguardarEvento(brokers, "pedido-criado", id);
        var esperado = ArquivoJson.de("json/eventos/pedido-criado.json").com("$.pedidoId", id).texto();
        JSONAssert.assertEquals(esperado, evento, JSONCompareMode.STRICT);
    }
}
