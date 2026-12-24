package io.exemplo.pedido.support;

import io.exemplo.pedido.ferramentas.infra.InfraInitializer;
import io.exemplo.pedido.ferramentas.infra.LimpezaDeDados;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EmbeddedKafka(partitions = 1)
@ContextConfiguration(initializers = InfraInitializer.class)
@ExtendWith(LimpezaDeDados.class)
@Import(ClientesDeTeste.class)
@ActiveProfiles("ft")
public @interface FunctionalTest {}
