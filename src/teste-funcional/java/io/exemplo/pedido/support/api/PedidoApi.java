package io.exemplo.pedido.support.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.time.Duration;

public final class PedidoApi {

    private final RequestSpecification spec;

    public PedidoApi(int porta) {
        this.spec = new RequestSpecBuilder()
            .setBaseUri("http://localhost")
            .setPort(porta)
            .setContentType(ContentType.JSON)
            .setConfig(RestAssuredConfig.config().logConfig(
                LogConfig.logConfig().enableLoggingOfRequestAndResponseIfValidationFails()))
            .build();
    }

    public Response criar(Object corpo) {
        return RestAssured.given(spec).body(corpo).post("/pedidos");
    }

    public Response buscar(String id) {
        return RestAssured.given(spec).get("/pedidos/{id}", id);
    }

    public void aguardarStatus(String id, String status) {
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
            assertThat(buscar(id).<String>path("status")).isEqualTo(status));
    }
}
