package io.exemplo.pedido.fixtures.builders;

import static io.exemplo.pedido.fixtures.builders.ItemBuilder.umItem;

import io.exemplo.pedido.model.entity.Pedido;
import io.exemplo.pedido.model.enums.Status;
import java.time.Instant;
import java.util.List;

public final class PedidoBuilder {

    private PedidoBuilder() {}

    // Devolve o builder do Lombok já preenchido com valores válidos
    public static Pedido.PedidoBuilder umPedido() {
        return Pedido.builder()
            .clienteId("cliente-padrao")
            .status(Status.PENDENTE)
            .itens(List.of(umItem().build()))
            .expiraEm(Instant.parse("2030-01-01T00:00:00Z"));
    }
}
