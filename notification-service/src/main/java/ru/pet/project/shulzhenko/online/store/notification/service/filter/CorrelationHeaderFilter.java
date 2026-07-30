package ru.pet.project.shulzhenko.online.store.notification.service.filter;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.util.Headers;

import java.util.Optional;
import java.util.UUID;

/**
 * Фильтр для добавления сквозного ID в MDC. Подключается как стартер.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationHeaderFilter implements WebFilter {

    /**
     * Фильтр для добавления ID в заголовки запроса и ответа
     * <p>Алгоритм работы:</p>
     * <i>1. Получаем ID из заголовка X-Correlation-Id, если он пуст, то генерируем новый</i><br>
     * <i>2. Создаём новый модифицированный запрос, добавляем в него заголовок correlationId</i><br>
     * <i>3. Создаем модифицированный exchange</i><br>
     * <i>4. В начале запроса добавляем в MDC correlationId</i><br>
     * <i>5. В конце очищаем MDC</i><br>
     *
     * @param exchange контейнер, содержащий HTTP запрос и ответ
     * @param chain    цепочка фильтров
     * @return Mono – асинхронную операцию без возвращаемого значения
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String correlationId = getCorrelationId(exchange.getRequest());
        ServerHttpRequest request = exchange.getRequest()
                .mutate()
                .header(Headers.CORRELATION_ID_HEADER.getName(), correlationId)
                .build();
        exchange.getResponse()
                .getHeaders()
                .set(Headers.CORRELATION_ID_HEADER.getName(), correlationId);
        return chain.filter(exchange.mutate()
                        .request(request)
                        .build()
                )
                .contextWrite(ctx ->
                        ctx.put(
                                Headers.CORRELATION_ID_MDC_KEY.getName(),
                                correlationId
                        )
                );
    }

    /**
     * Метод проверяет наличие correlationId в заголовке запроса и возвращает его или создает новый.
     *
     * @param request http запрос
     * @return correlationId заголовок
     */
    private String getCorrelationId(ServerHttpRequest request) {
        return Optional.ofNullable(
                        request.getHeaders()
                                .getFirst(
                                        Headers.CORRELATION_ID_HEADER.getName()
                                )
                )
                .filter(correlationId -> !correlationId.isEmpty())
                .orElseGet(() -> UUID.randomUUID().toString());
    }
}