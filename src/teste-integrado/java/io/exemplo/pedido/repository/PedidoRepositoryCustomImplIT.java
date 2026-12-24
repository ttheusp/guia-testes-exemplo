package io.exemplo.pedido.repository;

import static io.exemplo.pedido.fixtures.PedidoFixture.pedidoPago;
import static io.exemplo.pedido.fixtures.builders.PedidoBuilder.umPedido;
import static org.assertj.core.api.Assertions.assertThat;

import io.exemplo.pedido.model.enums.Status;
import io.exemplo.pedido.support.MongoRepositoryTest;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@MongoRepositoryTest
class PedidoRepositoryCustomImplIT {

    static final Instant AGORA = Instant.parse("2026-12-21T12:00:00Z");

    @Autowired PedidoRepository repository;

    @BeforeEach
    void limpar() {
        repository.deleteAll();
    }

    @Test
    void deveCancelarSoPendentesExpirados_quandoHaOutrosPedidos() {
        // dado
        var expirado = repository.save(umPedido().expiraEm(AGORA.minusSeconds(1)).build());
        var noLimite = repository.save(umPedido().expiraEm(AGORA).build());
        var pago = repository.save(pedidoPago().toBuilder().expiraEm(AGORA.minusSeconds(1)).build());

        // quando
        var cancelados = repository.cancelarExpirados(AGORA);

        // então
        assertThat(cancelados).isEqualTo(1);
        assertThat(repository.findById(expirado.getId()).orElseThrow().getStatus()).isEqualTo(Status.CANCELADO);
        assertThat(repository.findById(noLimite.getId()).orElseThrow().getStatus()).isEqualTo(Status.PENDENTE);
        assertThat(repository.findById(pago.getId()).orElseThrow().getStatus()).isEqualTo(Status.PAGO);
    }

    @Test
    void deveRetornarSoPendentes_quandoExistemPedidosEmVariosStatus() {
        // dado
        var pendente = umPedido().build();
        repository.saveAll(List.of(pendente, pedidoPago()));

        // quando
        var resultado = repository.findByStatus(Status.PENDENTE);

        // então
        assertThat(resultado).singleElement().satisfies(pedido -> {
            assertThat(pedido.getId()).isEqualTo(pendente.getId());
            assertThat(pedido.getCriadoEm()).isNotNull();
        });
    }
}
