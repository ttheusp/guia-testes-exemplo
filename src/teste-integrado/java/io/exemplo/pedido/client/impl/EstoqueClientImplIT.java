package io.exemplo.pedido.client.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import io.exemplo.pedido.client.EstoqueClient;
import io.exemplo.pedido.exception.EstoqueIndisponivelException;
import io.exemplo.pedido.exception.NotFoundException;
import io.exemplo.pedido.ferramentas.stubs.EstoqueStub;
import io.exemplo.pedido.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class EstoqueClientImplIT {

    @Autowired EstoqueClient client;
    EstoqueStub estoque = EstoqueStub.instancia();

    @Test
    void deveRetornarQuantidade_quandoServicoResponde() {
        // dado
        estoque.comDisponibilidade("SKU-1", 7);

        // quando
        var quantidade = client.disponivel("SKU-1");

        // então
        assertThat(quantidade).isEqualTo(7);
    }

    @Test
    void deveLancarNotFound_quandoServicoRetorna404() {
        // dado
        estoque.naoEncontrado();

        // quando
        var erro = catchThrowable(() -> client.disponivel("SKU-1"));

        // então
        assertThat(erro).isInstanceOf(NotFoundException.class);
    }

    @Test
    void deveLancarIndisponivel_quandoServicoRetorna500() {
        // dado
        estoque.indisponivel();

        // quando
        var erro = catchThrowable(() -> client.disponivel("SKU-1"));

        // então
        assertThat(erro).isInstanceOf(EstoqueIndisponivelException.class);
    }

    @Test
    void deveLancarIndisponivel_quandoServicoDemora() {
        // dado
        estoque.lento(2_000);

        // quando
        var erro = catchThrowable(() -> client.disponivel("SKU-1"));

        // então
        assertThat(erro).isInstanceOf(EstoqueIndisponivelException.class);
    }
}
