package ru.pet.project.shulzhenko.online.store.common.core.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import ru.pet.project.shulzhenko.online.store.common.core.util.Headers;

import java.io.IOException;
import java.util.UUID;

/**
 * Фильтр для добавления сквозного ID в MDC. Подключается как стартер.
 */
@Component
public abstract class AbstractCorrelationHeaderFilter implements Filter {

    /**
     * Метод для фильтрации запросов
     * <p>Алгоритм работы:</p>
     * <i>1. Получаем заголовок X-Correlation-Id из запроса</i><br>
     * <i>2. Добавляем заголовок в MDC</i><br>
     * <i>3. Передаём управление другому фильтру</i><br>
     * @param servletRequest HTTP запрос
     * @param servletResponse HTTP ответ
     * @param filterChain цепочка фильтров
     * @throws IOException
     * @throws ServletException
     */
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        String correlationId = request.getHeader(Headers.CORRELATION_ID_HEADER.getName());

        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }

        MDC.put(Headers.CORRELATION_ID_MDC_KEY.getName(), correlationId);
        response.setHeader(Headers.CORRELATION_ID_HEADER.getName(), correlationId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(Headers.CORRELATION_ID_MDC_KEY.getName());
        }
    }
}