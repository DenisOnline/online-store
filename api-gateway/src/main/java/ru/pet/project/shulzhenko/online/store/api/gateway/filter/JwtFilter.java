package ru.pet.project.shulzhenko.online.store.api.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.security.UserDetailsImpl;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.JwtService;

import java.util.Optional;

/**
 * Фильтр JWT для Spring Security.
 *
 * <p>Проверяет наличие и валидность JWT в заголовке Authorization.
 * Если токен валиден, устанавливает {@link UserDetailsImpl} в SecurityContext.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtFilter implements WebFilter {

    public static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final ReactiveUserDetailsService userDetailsService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        return getTokenFromRequest(exchange.getRequest())
                .flatMap(this::createAuthentication)
                .map(Optional::of)
                .onErrorResume(JwtException.class, e -> {
                    log.debug("Invalid JWT token, proceeding as unauthenticated", e);
                    return Mono.just(Optional.empty());
                })
                .defaultIfEmpty(Optional.empty())
                .flatMap(maybeAuth -> maybeAuth
                        .map(authentication -> chain.filter(exchange)
                                .contextWrite(ReactiveSecurityContextHolder.withSecurityContext(
                                        Mono.just(new SecurityContextImpl(authentication)))
                                )
                        )
                        .orElseGet(() -> chain.filter(exchange)));
    }


    /**
     * Извлекает JWT-токен из заголовка Authorization.
     *
     * @param request HTTP-запрос
     * @return JWT-токен или {@code null} если отсутствует
     */
    private Mono<String> getTokenFromRequest(ServerHttpRequest request) {
        return Mono.justOrEmpty(request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION))
                .filter(header -> header != null && header.startsWith(BEARER_PREFIX))
                .map(header -> header.substring(BEARER_PREFIX.length()));
    }

    /**
     * Устанавливает пользователя в SecurityContext на основе токена.
     *
     * @param token JWT-токен
     */
    private Mono<UsernamePasswordAuthenticationToken> createAuthentication(String token) {
        return jwtService.validateAndParseClaims(token)
                .map(Claims::getSubject)
                .flatMap(userDetailsService::findByUsername)
                .map(userDetails ->
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        )
                );
    }
}