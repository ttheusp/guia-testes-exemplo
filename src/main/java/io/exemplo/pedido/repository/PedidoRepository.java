package io.exemplo.pedido.repository;

import io.exemplo.pedido.model.entity.Pedido;
import io.exemplo.pedido.model.enums.Status;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PedidoRepository extends MongoRepository<Pedido, String>, PedidoRepositoryCustom {
    List<Pedido> findByStatus(Status status);
}
