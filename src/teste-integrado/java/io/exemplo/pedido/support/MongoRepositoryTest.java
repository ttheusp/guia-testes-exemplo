package io.exemplo.pedido.support;

import io.exemplo.pedido.config.MongoConfig;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

// Repositórios Mongo. O Flapdoodle sobe o Mongo na versão definida no application-it.yml.
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@DataMongoTest
@Import(MongoConfig.class)   // conversores e auditoria: a fatia não carrega @Configuration sozinha
@ActiveProfiles("it")
public @interface MongoRepositoryTest {}
