package io.exemplo.pedido.ferramentas.stubs;

import java.util.List;

// Único ponto de registro: serviço externo novo entra aqui
public final class Stubs {

    public static final List<StubHttp> TODOS = List.of(EstoqueStub.instancia());

    private Stubs() {}
}
