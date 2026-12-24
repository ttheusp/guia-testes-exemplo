package io.exemplo.pedido.mapper;

import io.exemplo.pedido.model.dto.PedidoRequest;
import io.exemplo.pedido.model.dto.PedidoResponse;
import io.exemplo.pedido.model.entity.Pedido;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PedidoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "expiraEm", ignore = true)
    @Mapping(target = "criadoEm", ignore = true)
    Pedido paraEntidade(PedidoRequest request);

    PedidoResponse paraResponse(Pedido pedido);
}
