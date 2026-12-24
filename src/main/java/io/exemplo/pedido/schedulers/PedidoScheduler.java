package io.exemplo.pedido.schedulers;

import io.exemplo.pedido.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PedidoScheduler {

    private final PedidoService service;

    @Scheduled(fixedDelay = 1000)
    public void cancelarExpirados() {
        service.cancelarExpirados();
    }
}
