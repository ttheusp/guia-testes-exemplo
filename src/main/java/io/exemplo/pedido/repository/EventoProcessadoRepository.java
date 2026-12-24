package io.exemplo.pedido.repository;

import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class EventoProcessadoRepository {

    private final StringRedisTemplate redis;

    /** Devolve true só na primeira vez que o evento aparece. */
    public boolean registrar(String eventoId) {
        return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent("evento:" + eventoId, "1", Duration.ofHours(1)));
    }
}
