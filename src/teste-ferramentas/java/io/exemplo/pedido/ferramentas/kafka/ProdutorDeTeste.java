package io.exemplo.pedido.ferramentas.kafka;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

public final class ProdutorDeTeste {

    private ProdutorDeTeste() {}

    public static void publicar(String brokers, String topico, String chave, String json) {
        Map<String, Object> config = Map.of("bootstrap.servers", brokers);
        try (var producer = new KafkaProducer<>(config, new StringSerializer(), new StringSerializer())) {
            producer.send(new ProducerRecord<>(topico, chave, json)).get(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new AssertionError("Falha ao publicar em " + topico, e);
        }
    }
}
