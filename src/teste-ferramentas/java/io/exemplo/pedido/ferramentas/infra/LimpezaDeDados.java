package io.exemplo.pedido.ferramentas.infra;

import io.exemplo.pedido.ferramentas.stubs.StubHttp;
import io.exemplo.pedido.ferramentas.stubs.Stubs;
import java.util.Set;
import org.bson.Document;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.junit.jupiter.SpringExtension;

// Antes de cada teste: esvazia Mongo e Redis e apaga a configuração dos stubs.
// Depois: falha se o componente chamou um serviço externo sem stub.
public final class LimpezaDeDados implements BeforeEachCallback, AfterEachCallback {

    // Coleções de referência, carregadas por migração: a limpeza não as apaga
    private static final Set<String> PRESERVADAS = Set.of();

    @Override
    public void beforeEach(ExtensionContext contexto) {
        var spring = SpringExtension.getApplicationContext(contexto);

        // deleteMany, e não drop: preserva os índices
        var mongo = spring.getBean(MongoTemplate.class);
        mongo.getCollectionNames().stream()
            .filter(nome -> !nome.startsWith("system.") && !nome.startsWith("mongock"))
            .filter(nome -> !PRESERVADAS.contains(nome))
            .forEach(nome -> mongo.getCollection(nome).deleteMany(new Document()));

        spring.getBeanProvider(StringRedisTemplate.class).ifAvailable(redis ->
            redis.execute((RedisCallback<Void>) conexao -> {
                conexao.serverCommands().flushDb();
                return null;
            }));

        Stubs.TODOS.forEach(StubHttp::reset);
    }

    @Override
    public void afterEach(ExtensionContext contexto) {
        Stubs.TODOS.forEach(StubHttp::falharSeHouveChamadaSemStub);
    }
}
