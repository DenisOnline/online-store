package ru.pet.project.shulzhenko.online.store.api.gateway.configuration;

import io.micrometer.context.ContextRegistry;
import jakarta.annotation.PostConstruct;
import org.slf4j.MDC;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация регистрации MDC в системе для переноса MSC между ThreadLocal при переключении
 * потоков в event-loop
 */
@Configuration
public class MdcContextConfiguration {

    public static final String CORRELATION_ID = "correlationId";

    @PostConstruct
    public void registerAccessor() {
        ContextRegistry.getInstance().registerThreadLocalAccessor(
                        CORRELATION_ID,
                        () -> MDC.get(CORRELATION_ID),
                        value -> MDC.put(CORRELATION_ID, value),
                        () -> MDC.remove(CORRELATION_ID)
                );
    }
}