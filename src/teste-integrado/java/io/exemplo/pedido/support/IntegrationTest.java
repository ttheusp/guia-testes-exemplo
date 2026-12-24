package io.exemplo.pedido.support;

import io.exemplo.pedido.ferramentas.infra.InfraInitializer;
import io.exemplo.pedido.ferramentas.infra.LimpezaDeDados;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

// Clientes HTTP, producers, listeners e Redis: contexto completo, infra embarcada.
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@EmbeddedKafka(partitions = 1)
@ContextConfiguration(initializers = InfraInitializer.class)
@ExtendWith(LimpezaDeDados.class)
@ActiveProfiles("it")
public @interface IntegrationTest {}
