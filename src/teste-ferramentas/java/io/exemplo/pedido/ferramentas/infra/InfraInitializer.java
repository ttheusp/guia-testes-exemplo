package io.exemplo.pedido.ferramentas.infra;

import io.exemplo.pedido.ferramentas.stubs.Stubs;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

// Informa ao componente os endereços do Redis embarcado e dos stubs
public class InfraInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext contexto) {
        TestPropertyValues.of(
            "spring.data.redis.host=localhost",
            "spring.data.redis.port=" + RedisEmbarcado.porta()
        ).applyTo(contexto);
        Stubs.TODOS.forEach(stub -> TestPropertyValues.of(stub.propriedade()).applyTo(contexto));
    }
}
