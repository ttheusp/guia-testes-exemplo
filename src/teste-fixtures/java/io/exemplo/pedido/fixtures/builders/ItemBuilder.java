package io.exemplo.pedido.fixtures.builders;

import io.exemplo.pedido.model.entity.Item;

public final class ItemBuilder {

    private ItemBuilder() {}

    public static Item.ItemBuilder umItem() {
        return Item.builder()
            .sku("SKU-PADRAO")
            .quantidade(1);
    }
}
