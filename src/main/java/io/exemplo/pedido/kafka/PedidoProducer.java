package io.exemplo.pedido.kafka;

import io.exemplo.pedido.model.entity.Pedido;

public interface PedidoProducer {
    void pedidoCriado(Pedido pedido);
}
