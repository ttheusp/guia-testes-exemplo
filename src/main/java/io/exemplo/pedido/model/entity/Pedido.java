package io.exemplo.pedido.model.entity;

import io.exemplo.pedido.model.enums.Status;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Document("pedidos")
public class Pedido {
    @Id private String id;
    private String clienteId;
    @Indexed private Status status;
    private List<Item> itens;
    private Instant expiraEm;
    @CreatedDate private Instant criadoEm;
}
