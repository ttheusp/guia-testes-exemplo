package io.exemplo.pedido.exception;

public class EstoqueIndisponivelException extends RuntimeException {
    public EstoqueIndisponivelException(Throwable causa) { super("Serviço de estoque indisponível", causa); }
}
