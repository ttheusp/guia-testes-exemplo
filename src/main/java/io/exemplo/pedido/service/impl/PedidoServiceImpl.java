package io.exemplo.pedido.service.impl;

import io.exemplo.pedido.client.EstoqueClient;
import io.exemplo.pedido.exception.EstoqueInsuficienteException;
import io.exemplo.pedido.exception.NotFoundException;
import io.exemplo.pedido.kafka.PedidoProducer;
import io.exemplo.pedido.mapper.PedidoMapper;
import io.exemplo.pedido.model.dto.PedidoRequest;
import io.exemplo.pedido.model.dto.PedidoResponse;
import io.exemplo.pedido.model.entity.Pedido;
import io.exemplo.pedido.model.enums.Status;
import io.exemplo.pedido.repository.PedidoRepository;
import io.exemplo.pedido.service.PedidoService;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidos;
    private final EstoqueClient estoque;
    private final PedidoProducer producer;
    private final PedidoMapper mapper;
    private final Clock clock;

    @Override
    public PedidoResponse criar(PedidoRequest request) {
        request.itens().forEach(item -> {
            if (estoque.disponivel(item.sku()) < item.quantidade()) {
                throw new EstoqueInsuficienteException(item.sku());
            }
        });
        var pedido = mapper.paraEntidade(request);
        pedido.setStatus(Status.PENDENTE);
        pedido.setExpiraEm(Instant.now(clock).plus(Duration.ofDays(1)));
        var salvo = pedidos.save(pedido);
        producer.pedidoCriado(salvo);
        return mapper.paraResponse(salvo);
    }

    @Override
    public PedidoResponse buscar(String id) {
        return mapper.paraResponse(obter(id));
    }

    @Override
    public void pagar(String id) {
        var pedido = obter(id);
        pedido.setStatus(Status.PAGO);
        pedidos.save(pedido);
    }

    @Override
    public void cancelarExpirados() {
        pedidos.cancelarExpirados(Instant.now(clock));
    }

    private Pedido obter(String id) {
        return pedidos.findById(id).orElseThrow(() -> new NotFoundException(id));
    }
}
