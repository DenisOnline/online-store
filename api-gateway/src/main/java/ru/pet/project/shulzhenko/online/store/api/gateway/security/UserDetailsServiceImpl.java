package ru.pet.project.shulzhenko.online.store.api.gateway.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.repository.UserRepository;

/**
 * Сервис для загрузки пользовательских данных по имени пользователя.
 *
 * <p>Реализует {@link UserDetailsService} для интеграции с Spring Security.
 * Используется для аутентификации пользователей по username.</p>
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements ReactiveUserDetailsService {

    private final UserRepository userRepository;

    /**
    * Description: Метод для загрузки пользователя по имени пользователя.
    *
    * @author ShulzhenkoDS
     * @param username
    * @return UserDetailsImpl
    */
    @Override
    public Mono<UserDetails> findByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new UsernameNotFoundException(username)))
                .map(UserDetailsImpl::new);
    }
}