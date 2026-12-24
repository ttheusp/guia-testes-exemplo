package io.exemplo.pedido.fixtures;

import static io.exemplo.pedido.fixtures.builders.PedidoBuilder.umPedido;

import io.exemplo.pedido.model.entity.Pedido;
import io.exemplo.pedido.model.enums.Status;

public final class PedidoFixture {

    private PedidoFixture() {}

    public static Pedido pedidoPago() {
        return umPedido().status(Status.PAGO).build();
    }
}
