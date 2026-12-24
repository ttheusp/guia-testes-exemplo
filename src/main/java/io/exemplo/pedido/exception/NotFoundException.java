package io.exemplo.pedido.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String id) { super("Não encontrado: " + id); }
}
