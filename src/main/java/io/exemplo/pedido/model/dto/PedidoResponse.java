package io.exemplo.pedido.model.dto;

import io.exemplo.pedido.model.enums.Status;
import java.util.List;

public record PedidoResponse(String id, String clienteId, Status status, List<ItemRequest> itens) {}
