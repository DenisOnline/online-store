package ru.pet.project.shulzhenko.online.store.api.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.security.UserDetailsImpl;
import ru.pet.project.shulzhenko.online.store.common.core.util.Headers;

@Component
public class UserIdHeaderFilter implements GlobalFilter, Ordered {

    /**
     * <p>Фильтр делает следующее:</p>
     * <i>1. Получаем security контекст.</i>
     * <i>2. Из контекста получаем объект аутентификации.</i>
     * <i>3. Проверяем, что объект аутентификации не null и был ли реализован на UserDetailsImpl.</i>
     * <i>4. Создаём модифицированный запрос и добавляем в него заголовок X-User-Id с userId через userDetails.</i>
     * <i>5. Создаём модифицированный exchange и кладём в него модифицированный запрос</i>
     * <i>6. Передаёт модифицированный exchange дальше по цепочке фильтров.</i>
     * <p>Если пользователь не найден, запрос просто идёт дальше без header.</p>
     * @param exchange контейнер, содержащий HTTP запрос и ответ
     * @param chain цепочка фильтров
     * @return Mono<Void> - ответ c заголовком X-User-Id
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .flatMap(auth -> {
                    if (auth != null && auth.getPrincipal() instanceof UserDetailsImpl userDetails) {
                        ServerHttpRequest modifiedRequest = exchange.getRequest()
                                .mutate()
                                .header(
                                        Headers.X_USER_ID_HEADER.getName(),
                                        userDetails.getUserId().toString()
                                )
                                .build();
                        return chain.filter(
                                exchange.mutate()
                                        .request(modifiedRequest)
                                        .build()
                        );
                    }
                    return chain.filter(exchange);
                })
                .switchIfEmpty(chain.filter(exchange));
    }

    /**
     * <p>Приоритет фильтра.</p>
     * @return int - приоритет фильтра
     */
    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 1;
    }
}