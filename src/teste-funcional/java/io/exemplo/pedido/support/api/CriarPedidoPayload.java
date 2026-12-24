package io.exemplo.pedido.support.api;

import java.util.List;

// Record do teste, escrito à mão
public record CriarPedidoPayload(String clienteId, List<Item> itens) {

    public record Item(String sku, int quantidade) {}

    public static CriarPedidoPayload pedidoComItem(String sku, int quantidade) {
        return new CriarPedidoPayload("cliente-ft", List.of(new Item(sku, quantidade)));
    }
}
