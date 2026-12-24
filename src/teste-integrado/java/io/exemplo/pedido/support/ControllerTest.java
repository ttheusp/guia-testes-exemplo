package io.exemplo.pedido.support;

import io.exemplo.pedido.service.PedidoService;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

// Controllers. Sem lista em @WebMvcTest: carrega todos, num só contexto.
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@WebMvcTest
@MockitoBean(types = {PedidoService.class})   // todos os services usados por controllers
@ActiveProfiles("it")
public @interface ControllerTest {}
