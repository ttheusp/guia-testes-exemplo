package io.exemplo.pedido.model.entity;

import lombok.Builder;

@Builder
public record Item(String sku, int quantidade) {}
