package io.exemplo.pedido.client.impl;

import io.exemplo.pedido.client.EstoqueClient;
import io.exemplo.pedido.exception.EstoqueIndisponivelException;
import io.exemplo.pedido.exception.NotFoundException;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
class EstoqueClientImpl implements EstoqueClient {

    record Disponibilidade(String sku, int disponivel) {}

    private final RestClient http;

    EstoqueClientImpl(RestClient.Builder builder,
                      @Value("${clients.estoque.url}") String url,
                      @Value("${clients.estoque.timeout}") Duration timeout) {
        var fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(timeout);
        fabrica.setReadTimeout(timeout);
        this.http = builder.baseUrl(url).requestFactory(fabrica).build();
    }

    @Override
    public int disponivel(String sku) {
        try {
            return http.get().uri("/estoque/{sku}", sku).retrieve().body(Disponibilidade.class).disponivel();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException(sku);
        } catch (RestClientException e) {
            throw new EstoqueIndisponivelException(e);
        }
    }
}
