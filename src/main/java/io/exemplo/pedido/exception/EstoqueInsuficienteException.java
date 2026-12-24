package io.exemplo.pedido.exception;

public class EstoqueInsuficienteException extends RuntimeException {
    public EstoqueInsuficienteException(String sku) { super("Estoque insuficiente: " + sku); }
}
