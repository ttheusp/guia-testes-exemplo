package io.exemplo.pedido.support.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.exemplo.pedido.ferramentas.kafka.ConsumidorDeTeste;
import io.exemplo.pedido.ferramentas.kafka.ProdutorDeTeste;

// Eventos publicados pelo componente, vistos de fora
public final class EventosPedido {

    private final String brokers;

    public EventosPedido(String brokers) {
        this.brokers = brokers;
    }

    public JsonNode aguardarPedidoCriado(String id) {
        return ler(ConsumidorDeTeste.aguardarEvento(brokers, "pedido-criado", id));
    }

    public void publicarPagamentoConfirmado(String eventoId, String pedidoId) {
        ProdutorDeTeste.publicar(brokers, "pagamento-confirmado", pedidoId, """
            {"eventoId": "%s", "pedidoId": "%s"}
            """.formatted(eventoId, pedidoId));
    }

    private static JsonNode ler(String json) {
        try {
            return new ObjectMapper().readTree(json);
        } catch (JsonProcessingException e) {
            throw new AssertionError("Evento não é um JSON válido: " + json, e);
        }
    }
}
