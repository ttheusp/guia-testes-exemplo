package io.exemplo.pedido.service.impl;

import static io.exemplo.pedido.fixtures.builders.ItemRequestBuilder.umItemRequest;
import static io.exemplo.pedido.fixtures.builders.PedidoRequestBuilder.umPedidoRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.assertArg;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import io.exemplo.pedido.client.EstoqueClient;
import io.exemplo.pedido.exception.EstoqueInsuficienteException;
import io.exemplo.pedido.kafka.PedidoProducer;
import io.exemplo.pedido.mapper.PedidoMapper;
import io.exemplo.pedido.model.enums.Status;
import io.exemplo.pedido.repository.PedidoRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PedidoServiceImplTest {

    @Mock PedidoRepository pedidos;
    @Mock EstoqueClient estoque;
    @Mock PedidoProducer producer;

    PedidoMapper mapper = Mappers.getMapper(PedidoMapper.class);   // real
    Clock clock = Clock.fixed(Instant.parse("2026-12-21T12:00:00Z"), ZoneOffset.UTC);

    PedidoServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PedidoServiceImpl(pedidos, estoque, producer, mapper, clock);
    }

    @Test
    void deveCriarPedidoPendente_quandoHaEstoque() {
        // dado
        var item = umItemRequest().sku("SKU-1").quantidade(5).build();
        var request = umPedidoRequest().itens(List.of(item)).build();
        given(estoque.disponivel("SKU-1")).willReturn(5);
        given(pedidos.save(any())).willAnswer(chamada -> chamada.getArgument(0));

        // quando
        var pedido = service.criar(request);

        // então
        assertThat(pedido.status()).isEqualTo(Status.PENDENTE);
        assertThat(pedido.itens()).containsExactly(item);
        then(pedidos).should().save(assertArg(salvo ->
            assertThat(salvo.getExpiraEm()).isEqualTo("2026-12-22T12:00:00Z")));
        then(producer).should().pedidoCriado(any());
    }

    @Test
    void deveRejeitarPedido_quandoEstoqueInsuficiente() {
        // dado
        var item = umItemRequest().sku("SKU-1").quantidade(5).build();
        var request = umPedidoRequest().itens(List.of(item)).build();
        given(estoque.disponivel("SKU-1")).willReturn(2);

        // quando
        var erro = catchThrowable(() -> service.criar(request));

        // então
        assertThat(erro)
            .isInstanceOf(EstoqueInsuficienteException.class)
            .hasMessageContaining("SKU-1");
        then(pedidos).shouldHaveNoInteractions();
    }
}
