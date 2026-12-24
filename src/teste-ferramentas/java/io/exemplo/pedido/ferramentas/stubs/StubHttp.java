package io.exemplo.pedido.ferramentas.stubs;

import static com.github.tomakehurst.wiremock.client.WireMock.any;
import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.notFound;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;

// Base dos stubs: ciclo de vida e falhas comuns a qualquer serviço externo
public abstract class StubHttp {

    private final String propriedadeDaUrl;
    protected final WireMockServer servidor =
        new WireMockServer(WireMockConfiguration.options().dynamicPort());

    protected StubHttp(String propriedadeDaUrl) {
        this.propriedadeDaUrl = propriedadeDaUrl;
        servidor.start();
    }

    public String propriedade() {
        return propriedadeDaUrl + "=" + servidor.baseUrl();
    }

    public void naoEncontrado() {
        servidor.stubFor(any(anyUrl()).willReturn(notFound()));
    }

    public void indisponivel() {
        servidor.stubFor(any(anyUrl()).willReturn(serverError()));
    }

    public void lento(int milissegundos) {
        servidor.stubFor(any(anyUrl()).willReturn(ok().withFixedDelay(milissegundos)));
    }

    // Chamada sem stub recebe 404 do WireMock; sem esta verificação, parece um 404 do serviço
    public void falharSeHouveChamadaSemStub() {
        servidor.checkForUnmatchedRequests();
    }

    public void reset() {
        servidor.resetAll();
    }
}
