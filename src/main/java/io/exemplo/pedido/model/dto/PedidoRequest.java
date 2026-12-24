package io.exemplo.pedido.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Builder;

@Builder
public record PedidoRequest(@NotBlank String clienteId, @NotEmpty List<@Valid ItemRequest> itens) {}
