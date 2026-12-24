package io.exemplo.pedido.service;

import io.exemplo.pedido.model.dto.PedidoRequest;
import io.exemplo.pedido.model.dto.PedidoResponse;

public interface PedidoService {
    PedidoResponse criar(PedidoRequest request);
    PedidoResponse buscar(String id);
    void pagar(String id);
    void cancelarExpirados();
}
