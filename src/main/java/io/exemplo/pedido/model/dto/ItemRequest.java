package io.exemplo.pedido.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

@Builder
public record ItemRequest(@NotBlank String sku, @Positive int quantidade) {}
