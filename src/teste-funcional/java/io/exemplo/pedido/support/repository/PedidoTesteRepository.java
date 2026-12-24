package io.exemplo.pedido.support.repository;

import java.util.Optional;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.data.repository.Repository;

// Estende Repository, e não MongoRepository: sem save(), que apagaria os campos fora do record
public interface PedidoTesteRepository extends Repository<PedidoGravado, String> {

    Optional<PedidoGravado> findById(String id);

    long count();

    // Só para estado que a API não permite preparar (FUN-04)
    @Query("{ '_id': ?0 }")
    @Update("{ '$set': { 'status': ?1 } }")
    void alterarStatus(String id, String status);
}
