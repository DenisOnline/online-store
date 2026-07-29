package ru.pet.project.shulzhenko.online.store.order.service.configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "retryabletask")
public class RetryableTaskProperties {

    /**
     * Сколько задач брать за один polling
     */
    private int limit;

    /**
     * Таймаут блокировки задачи (сек)
     */
    private long timeoutInSeconds;

    /**
     * Период запуска scheduler (мс)
     */
    private long schedulerRate;
}