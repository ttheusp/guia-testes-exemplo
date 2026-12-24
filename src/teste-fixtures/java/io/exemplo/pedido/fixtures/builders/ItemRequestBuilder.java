package io.exemplo.pedido.fixtures.builders;

import io.exemplo.pedido.model.dto.ItemRequest;

public final class ItemRequestBuilder {

    private ItemRequestBuilder() {}

    public static ItemRequest.ItemRequestBuilder umItemRequest() {
        return ItemRequest.builder()
            .sku("SKU-PADRAO")
            .quantidade(1);
    }
}
