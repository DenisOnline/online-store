package ru.pet.project.shulzhenko.online.store.api.gateway.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.server.SecurityWebFilterChain;
import ru.pet.project.shulzhenko.online.store.api.gateway.filter.JwtFilter;
import ru.pet.project.shulzhenko.online.store.api.gateway.security.handler.CustomAccessDeniedHandler;
import ru.pet.project.shulzhenko.online.store.api.gateway.security.handler.JwtAuthenticationEntryPoint;

import static ru.pet.project.shulzhenko.online.store.api.gateway.entity.Role.ADMIN;
import static ru.pet.project.shulzhenko.online.store.api.gateway.entity.Role.USER;

/**
 * Конфигурация безопасности Spring Security.
 *
 * <p>Настраивает аутентификацию и авторизацию, фильтры JWT, обработку отказа в доступе
 * и неавторизованных запросов, а также стратегию сессий Stateless.</p>
 *
 * <p>Настраивает доступ к различным эндпоинтам:</p>
 * <ul>
 *     <li>Публичные: регистрация, логин, обновление токена, Swagger</li>
 *     <li>Доступные только ADMIN: пользователи, просмотр и изменение заказов</li>
 *     <li>Остальные запросы требуют аутентификации</li>
 * </ul>
 */
@Configuration
@RequiredArgsConstructor
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class SecurityConfiguration {

    private static final String[] PUBLIC_ENDPOINTS = {
            "/api/auth/**",
            "/docs/**",
            "/docs-json/**",
            "/docs-json",
            "/webjars/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-resources/**",
            "/actuator/prometheus/**"
    };

    private static final String[] AUTHORIZED_ENDPOINTS = {
            "/api/users/**",
            "/api/orders/**",
            "/api/products/**"
    };

    private static final String[] USER_AUTHORITIES = {
            ADMIN.getAuthority(),
            USER.getAuthority()
    };

    private final JwtFilter jwtFilter;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    /**
     * Настройка цепочки фильтров безопасности.
     *
     * @param http объект {@link HttpSecurity}
     * @return {@link SecurityFilterChain} с настройками безопасности
     * @throws Exception если не удалось настроить фильтры
     */
    @Bean
    public SecurityWebFilterChain filterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(auth -> auth
                        .pathMatchers(PUBLIC_ENDPOINTS)
                        .permitAll()
                        .pathMatchers(AUTHORIZED_ENDPOINTS)
                        .hasAnyAuthority(USER_AUTHORITIES)
                        .anyExchange()
                        .authenticated()
                )
                .addFilterAt(jwtFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler(accessDeniedHandler)
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                )
                .build();
    }

    /**
     * Создает бин {@link PasswordEncoder} для хэширования паролей.
     *
     * @return {@link BCryptPasswordEncoder}
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}