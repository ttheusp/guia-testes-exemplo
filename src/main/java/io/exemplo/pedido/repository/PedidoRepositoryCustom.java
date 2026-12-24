package io.exemplo.pedido.repository;

import java.time.Instant;

public interface PedidoRepositoryCustom {
    long cancelarExpirados(Instant agora);
}
