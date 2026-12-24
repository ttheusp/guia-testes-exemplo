package io.exemplo.pedido.ferramentas.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

public final class ConsumidorDeTeste {

    private ConsumidorDeTeste() {}

    // Espera o evento com esta chave. Filtra porque o tópico guarda mensagens de outros testes
    public static String aguardarEvento(String brokers, String topico, String chave) {
        Map<String, Object> config = Map.of(
            "bootstrap.servers", brokers,
            "group.id", "teste-" + UUID.randomUUID(),   // grupo novo: não divide mensagens com ninguém
            "auto.offset.reset", "earliest");           // lê desde o início: não perde o que já foi publicado
        var recebidos = new ArrayList<String>();
        try (var consumer = new KafkaConsumer<>(config, new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of(topico));
            await().pollInSameThread().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
                consumer.poll(Duration.ofMillis(200)).forEach(evento -> {
                    if (chave.equals(evento.key())) {
                        recebidos.add(evento.value());
                    }
                });
                assertThat(recebidos).as("eventos em %s com a chave %s", topico, chave).hasSize(1);
            });
        }
        return recebidos.getFirst();
    }
}
