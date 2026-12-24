package io.exemplo.pedido.repository;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.data.mongodb.core.query.Update.update;

import io.exemplo.pedido.model.entity.Pedido;
import io.exemplo.pedido.model.enums.Status;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;

@RequiredArgsConstructor
class PedidoRepositoryCustomImpl implements PedidoRepositoryCustom {

    private final MongoTemplate mongo;

    @Override
    public long cancelarExpirados(Instant agora) {
        var expirados = query(where("status").is(Status.PENDENTE).and("expiraEm").lt(agora));
        return mongo.updateMulti(expirados, update("status", Status.CANCELADO), Pedido.class).getModifiedCount();
    }
}
