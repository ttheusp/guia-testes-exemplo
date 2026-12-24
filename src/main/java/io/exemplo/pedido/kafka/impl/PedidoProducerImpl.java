package io.exemplo.pedido.kafka.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.exemplo.pedido.kafka.PedidoProducer;
import io.exemplo.pedido.model.entity.Pedido;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class PedidoProducerImpl implements PedidoProducer {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    @Override
    public void pedidoCriado(Pedido pedido) {
        try {
            var corpo = json.writeValueAsString(Map.of("pedidoId", pedido.getId(), "clienteId", pedido.getClienteId()));
            kafka.send("pedido-criado", pedido.getId(), corpo);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
