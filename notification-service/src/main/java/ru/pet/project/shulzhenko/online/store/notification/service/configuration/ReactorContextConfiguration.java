package ru.pet.project.shulzhenko.online.store.notification.service.configuration;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Hooks;

/**
 *  Конфигурация включает автоматическую передачу контекста (ThreadLocal) через границы
 *  разных потоков в библиотеке Reactor. Работает совместно с MdcContextConfiguration чтобы
 *  не терять correlationId при асинхронной обработке при переключении потоков в event-loop
 */
@Configuration
public class ReactorContextConfiguration {
    @PostConstruct
    public void init() {
        Hooks.enableAutomaticContextPropagation();
    }
}