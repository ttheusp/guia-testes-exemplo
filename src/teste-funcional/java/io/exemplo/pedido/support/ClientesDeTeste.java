package io.exemplo.pedido.support;

import io.exemplo.pedido.support.api.PedidoApi;
import io.exemplo.pedido.support.kafka.EventosPedido;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;

// @Lazy: a porta só existe depois que o servidor sobe
@Lazy
@TestConfiguration(proxyBeanMethods = false)
class ClientesDeTeste {

    @Bean
    PedidoApi pedidoApi(@LocalServerPort int porta) {
        return new PedidoApi(porta);
    }

    @Bean
    EventosPedido eventosPedido(@Value("${spring.embedded.kafka.brokers}") String brokers) {
        return new EventosPedido(brokers);
    }
}
