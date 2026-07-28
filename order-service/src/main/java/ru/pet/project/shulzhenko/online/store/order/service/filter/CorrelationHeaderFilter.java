package ru.pet.project.shulzhenko.online.store.order.service.filter;

import org.springframework.stereotype.Component;
import ru.pet.project.shulzhenko.online.store.common.core.filter.AbstractCorrelationHeaderFilter;

/**
 * Фильтр для добавления сквозного ID в MDC. Подключается как стартер.
 */
@Component
public class CorrelationHeaderFilter extends AbstractCorrelationHeaderFilter {
}