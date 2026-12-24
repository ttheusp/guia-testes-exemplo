package io.exemplo.pedido.support.repository;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// Record do teste: só os campos que os testes conferem
@Document("pedidos")
public record PedidoGravado(@Id String id, String clienteId, String status, Instant criadoEm) {}
