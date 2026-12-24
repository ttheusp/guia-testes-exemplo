package io.exemplo.pedido.repository;

import static org.assertj.core.api.Assertions.assertThat;

import io.exemplo.pedido.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

@IntegrationTest
class EventoProcessadoRepositoryIT {

    @Autowired EventoProcessadoRepository repository;
    @Autowired StringRedisTemplate redis;

    @Test
    void deveAceitarSoUmaVez_quandoEventoRepetido() {
        // quando
        var primeira = repository.registrar("evt-1");
        var segunda = repository.registrar("evt-1");

        // então
        assertThat(primeira).isTrue();
        assertThat(segunda).isFalse();
        assertThat(redis.getExpire("evento:evt-1")).isPositive();
    }
}
