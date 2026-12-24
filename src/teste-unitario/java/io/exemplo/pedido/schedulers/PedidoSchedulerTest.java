package io.exemplo.pedido.schedulers;

import static org.mockito.BDDMockito.then;

import io.exemplo.pedido.service.PedidoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoSchedulerTest {

    @Mock PedidoService service;
    @InjectMocks PedidoScheduler scheduler;

    @Test
    void deveCancelarExpirados_quandoAgendamentoDispara() {
        // quando
        scheduler.cancelarExpirados();

        // então
        then(service).should().cancelarExpirados();
    }
}
