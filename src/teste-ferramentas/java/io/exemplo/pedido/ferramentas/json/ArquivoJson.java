package io.exemplo.pedido.ferramentas.json;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.springframework.core.io.ClassPathResource;

// Lê um JSON de resources e troca só o que importa para o cenário
public final class ArquivoJson {

    private final DocumentContext corpo;

    private ArquivoJson(DocumentContext corpo) {
        this.corpo = corpo;
    }

    public static ArquivoJson de(String arquivo) {
        try (var json = new ClassPathResource(arquivo).getInputStream()) {
            return new ArquivoJson(JsonPath.parse(json));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Caminho inexistente falha: erro de digitação não passa despercebido
    public ArquivoJson com(String caminho, Object valor) {
        corpo.read(caminho);
        corpo.set(caminho, valor);
        return this;
    }

    public String texto() {
        return corpo.jsonString();
    }
}
