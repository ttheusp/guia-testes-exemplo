package io.exemplo.pedido.controller;

import static io.exemplo.pedido.fixtures.builders.ItemRequestBuilder.umItemRequest;
import static io.exemplo.pedido.fixtures.builders.PedidoRequestBuilder.umPedidoRequest;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.exemplo.pedido.exception.EstoqueInsuficienteException;
import io.exemplo.pedido.exception.NotFoundException;
import io.exemplo.pedido.ferramentas.json.ArquivoJson;
import io.exemplo.pedido.model.dto.PedidoResponse;
import io.exemplo.pedido.model.enums.Status;
import io.exemplo.pedido.service.PedidoService;
import io.exemplo.pedido.support.ControllerTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest
class PedidoControllerIT {

    @Autowired MockMvc mvc;
    @Autowired PedidoService service;   // mock vindo do @ControllerTest

    @Test
    void deveManterContrato_quandoPedidoCriado() throws Exception {
        // dado
        var itens = List.of(umItemRequest().sku("SKU-1").quantidade(2).build());
        var request = umPedidoRequest().clienteId("cliente-1").itens(itens).build();
        given(service.criar(request))   // o objeto esperado, nunca any()
            .willReturn(new PedidoResponse("123", "cliente-1", Status.PENDENTE, itens));

        // quando / então
        mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId": "cliente-1", "itens": [{"sku": "SKU-1", "quantidade": 2}]}
                """))
            .andExpect(status().isCreated())
            .andExpect(content().json("""
                {"id": "123", "clienteId": "cliente-1", "status": "PENDENTE",
                 "itens": [{"sku": "SKU-1", "quantidade": 2}]}
                """, JsonCompareMode.STRICT));
    }

    @Test
    void deveManterContrato_quandoPedidoConsultado() throws Exception {
        // dado
        var itens = List.of(umItemRequest().sku("SKU-1").quantidade(2).build());
        given(service.buscar("123")).willReturn(new PedidoResponse("123", "cliente-1", Status.PAGO, itens));

        // quando / então
        mvc.perform(get("/pedidos/{id}", "123"))
            .andExpect(status().isOk())
            .andExpect(content().json(
                ArquivoJson.de("json/respostas/pedido-consultado.json").texto(), JsonCompareMode.STRICT));
    }

    @Test
    void deveRetornar400_quandoSemItens() throws Exception {
        // quando / então
        mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId": "cliente-1", "itens": []}
                """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar404_quandoPedidoNaoExiste() throws Exception {
        // dado
        given(service.buscar("123")).willThrow(new NotFoundException("123"));

        // quando / então
        mvc.perform(get("/pedidos/{id}", "123"))
            .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar422_quandoEstoqueInsuficiente() throws Exception {
        // dado
        var itens = List.of(umItemRequest().sku("SKU-1").quantidade(2).build());
        var request = umPedidoRequest().clienteId("cliente-1").itens(itens).build();
        given(service.criar(request)).willThrow(new EstoqueInsuficienteException("SKU-1"));

        // quando / então
        mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON).content("""
                {"clienteId": "cliente-1", "itens": [{"sku": "SKU-1", "quantidade": 2}]}
                """))
            .andExpect(status().isUnprocessableEntity());
    }
}
