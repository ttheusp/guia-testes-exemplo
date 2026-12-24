package io.exemplo.pedido.repository;

import static io.exemplo.pedido.fixtures.builders.PedidoBuilder.umPedido;
import static org.assertj.core.api.Assertions.assertThat;

import io.exemplo.pedido.support.MongoRepositoryTest;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;

@MongoRepositoryTest
class PedidoDocumentoIT {

    @Autowired PedidoRepository repository;
    @Autowired MongoTemplate mongo;

    @BeforeEach
    void limpar() {
        repository.deleteAll();
    }

    @Test
    void deveManterFormatoDoDocumento_quandoPedidoSalvo() throws Exception {
        // dado
        var pedido = umPedido().build();

        // quando
        var id = repository.save(pedido).getId();

        // então: lê o documento cru, sem passar pela entidade
        var documento = mongo.findById(id, Document.class, "pedidos");
        assertThat(documento.remove("criadoEm")).isNotNull();   // muda a cada execução
        documento.remove("_id");
        documento.remove("_class");
        JSONAssert.assertEquals("""
            {"clienteId": "cliente-padrao", "status": "PENDENTE",
             "itens": [{"sku": "SKU-PADRAO", "quantidade": 1}],
             "expiraEm": {"$date": "2030-01-01T00:00:00Z"}}
            """, documento.toJson(), JSONCompareMode.STRICT);
    }
}
