package io.exemplo.pedido;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

// Representa os testes que já existiam antes do MR de estrutura
class TesteAntigoTest {
    @Test
    void deveContinuarRodando_quandoEstruturaMuda() {
        assertThat(1 + 1).isEqualTo(2);
    }
}
