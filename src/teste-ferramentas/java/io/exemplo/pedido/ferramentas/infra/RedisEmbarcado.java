package io.exemplo.pedido.ferramentas.infra;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import redis.embedded.RedisServer;

public final class RedisEmbarcado {

    private static final int PORTA = portaLivre();
    private static final RedisServer SERVIDOR = iniciar();

    private RedisEmbarcado() {}

    public static int porta() {
        return PORTA;
    }

    private static RedisServer iniciar() {
        try {
            var servidor = new RedisServer(PORTA);
            servidor.start();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> parar(servidor)));
            return servidor;
        } catch (IOException e) {
            throw new UncheckedIOException("Redis embarcado não iniciou", e);
        }
    }

    private static void parar(RedisServer servidor) {
        try {
            servidor.stop();
        } catch (IOException e) {
            // a JVM já está encerrando
        }
    }

    private static int portaLivre() {
        try (var socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
