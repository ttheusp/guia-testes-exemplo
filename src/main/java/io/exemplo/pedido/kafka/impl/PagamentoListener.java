package io.exemplo.pedido.kafka.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.exemplo.pedido.repository.EventoProcessadoRepository;
import io.exemplo.pedido.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class PagamentoListener {

    record PagamentoConfirmado(String eventoId, String pedidoId) {}

    private final PedidoService service;
    private final EventoProcessadoRepository processados;
    private final ObjectMapper json;

    @KafkaListener(topics = "pagamento-confirmado")
    void receber(String corpo) throws JsonProcessingException {
        var evento = json.readValue(corpo, PagamentoConfirmado.class);
        if (processados.registrar(evento.eventoId())) {
            service.pagar(evento.pedidoId());
        }
    }
}
