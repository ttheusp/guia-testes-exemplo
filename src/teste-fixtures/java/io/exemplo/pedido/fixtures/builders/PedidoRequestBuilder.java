package io.exemplo.pedido.fixtures.builders;

import static io.exemplo.pedido.fixtures.builders.ItemRequestBuilder.umItemRequest;

import io.exemplo.pedido.model.dto.PedidoRequest;
import java.util.List;

public final class PedidoRequestBuilder {

    private PedidoRequestBuilder() {}

    public static PedidoRequest.PedidoRequestBuilder umPedidoRequest() {
        return PedidoRequest.builder()
            .clienteId("cliente-padrao")
            .itens(List.of(umItemRequest().build()));
    }
}
