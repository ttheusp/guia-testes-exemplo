package io.exemplo.pedido.ferramentas.stubs;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

public final class EstoqueStub extends StubHttp {

    private static final EstoqueStub INSTANCIA = new EstoqueStub();

    private EstoqueStub() {
        super("clients.estoque.url");
    }

    public static EstoqueStub instancia() {
        return INSTANCIA;
    }

    public void comDisponibilidade(String sku, int quantidade) {
        servidor.stubFor(get(urlEqualTo("/estoque/" + sku))
            .willReturn(okJson("""
                {"sku": "%s", "disponivel": %d}
                """.formatted(sku, quantidade))));
    }
}
