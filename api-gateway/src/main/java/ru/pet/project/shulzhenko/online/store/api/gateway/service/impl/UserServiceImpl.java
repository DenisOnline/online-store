package ru.pet.project.shulzhenko.online.store.api.gateway.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserCredentialsRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserUpdateEmailRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.Role;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.User;
import ru.pet.project.shulzhenko.online.store.api.gateway.mapper.UserMapper;
import ru.pet.project.shulzhenko.online.store.api.gateway.repository.UserRepository;
import ru.pet.project.shulzhenko.online.store.api.gateway.security.UserDetailsImpl;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.UserService;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;

import java.util.UUID;

/**
 * Сервисный слой, отвечающий за управление пользователями системы.
 * <p>
 * Предоставляет операции:
 * <ul>
 *     <li>Регистрация пользователей;</li>
 *     <li>Получение списка пользователей с пагинацией;</li>
 *     <li>Получение пользователя по UUID;</li>
 *     <li>Получение пользователя по username;</li>
 *     <li>Обновление пользователя по UUID;</li>
 *     <li>Удаление пользователей.</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * Регистрация пользователя.
     * <p> Берем username из dto и проверяем его наличие в базе. </p>
     * <p> Если username уже существует, выбрасываем исключение. </p>
     * <p> Если username свободен, создаем пользователя, шифруем парол, назначаем роль {@link Role#USER} и сохраняем в базу. </p>
     * @param userCredentialsRequestDto данные для регистрации пользователя
     * @return
     */
    @Override
    @Transactional
    public Mono<UserDtoResponse> createUser(UserCredentialsRequestDto userCredentialsRequestDto) {
        log.info(LogType.USER_CREATE_START.getMessage(), userCredentialsRequestDto.username());
        return userRepository.existsByUsername(userCredentialsRequestDto.username())
                .filter(exists -> !exists)
                .switchIfEmpty(Mono.error(new UserException(
                        ErrorType.USERNAME_ALREADY_EXISTS,
                        userCredentialsRequestDto.username()
                )))
                .flatMap(__ -> {
                    User user = userMapper.toEntity(userCredentialsRequestDto);
                    user.setPassword(passwordEncoder.encode(userCredentialsRequestDto.password()));
                    user.setRole(Role.USER);
                    return userRepository.save(user);
                })
                .map(userMapper::toDto)
                .doOnSuccess(userDto -> log.info(
                        LogType.USER_CREATED.getMessage(),
                        userDto.id(),
                        userDto.username()
                ));
    }

    /**
     * Получение данных текущего пользователя.
     * @param userDetails данные текущего пользователя
     * @return данные пользователя
     * @throws UserException если пользователь не найден
     */
    @Override
    @Transactional(readOnly = true)
    public Mono<UserDtoResponse> me(UserDetailsImpl userDetails) {
        log.debug(LogType.AUTH_PROFILE_FETCH.getMessage(), userDetails.getUsername());
        return userRepository.findByUsername(userDetails.getUsername())
                .switchIfEmpty(Mono.error(new UserException(
                        ErrorType.NOT_FOUND_USERNAME,
                        userDetails.getUsername()
                )))
                .map(userMapper::toDto);
    }

    /**
     * Получение списка всех пользователей.
     * @return список пользователей
     */
    @Override
    @Transactional(readOnly = true)
    public Flux<UserDtoResponse> findAllUsers() {
        log.info(LogType.USER_FETCH_ALL_START.getMessage());
        return userRepository.findAll()
                .map(userMapper::toDto);
    }

    /**
     * Получение пользователя по UUID.
     * @param id UUID пользователя
     * @return dto с данными пользователя
     * @throws UserException если пользователь не найден
     */
    @Override
    @Transactional(readOnly = true)
    public Mono<UserDtoResponse> findUserById(UUID id) {
        log.info(LogType.USER_SEARCH_BY_UUID.getMessage(), id);
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserException(ErrorType.NO_SUCH_USER_BY_UUID, id)))
                .map(userMapper::toDto);
    }

    /**
     * Обновление пользователя по UUID.
     * @param id UUID пользователя
     * @param userUpdateEmailRequestDto dto с данными для обновления
     * @return dto с обновленными данными пользователя
     * @throws UserException если пользователь не найден
     */
    @Override
    @Transactional
    public Mono<UserDtoResponse> updateEmailUserById(UUID id, UserUpdateEmailRequestDto userUpdateEmailRequestDto) {
        log.info(LogType.UPDATE_USER_BY_UUID.getMessage(), id);
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserException(ErrorType.NO_SUCH_USER_BY_UUID, id.toString())))
                .filterWhen(user -> isValidUserEmail(user, userUpdateEmailRequestDto))
                .switchIfEmpty(Mono.error(new UserException(
                        ErrorType.USERNAME_ALREADY_EXISTS,
                        userUpdateEmailRequestDto.getEmail()
                )))
                .map(user -> {
                    user.setEmail(userUpdateEmailRequestDto.getEmail());
                    return user;
                })
                .flatMap(userRepository::save)
                .map(userMapper::toDto)
                .doOnSuccess(__ -> log.info(
                        LogType.UPDATE_USER_BY_UUID_SUCCESS.getMessage(),
                        id,
                        userUpdateEmailRequestDto.getEmail()
                ));
    }

    /**
     * Удаление пользователя по UUID.
     * @param id идентификатор пользователя
     * @return Mono<Void>, завершающийся успешно после удаления
     */
    @Override
    @Transactional
    public Mono<Void> deleteUserById(UUID id) {
        log.info(LogType.USER_DELETE_START.getMessage(), id);
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserException(ErrorType.NO_SUCH_USER_BY_UUID, id.toString())))
                .flatMap(userRepository::delete)
                .doOnSuccess(__ -> log.info(LogType.USER_DELETED.getMessage(), id));
    }

    /**
     * Проверка, является ли пользователь владельцем аккаунта.
     * @param id UUID пользователя
     * @param username username пользователя
     * @return true если пользователь является владельцем аккаунта, false если пользователь не владелец или не найден
     */
    @Override
    public Mono<Boolean> isAccountOwner(UUID id, String username) {
        return Mono.justOrEmpty(id)
                .flatMap(userRepository::findById)
                .map(user -> user.getUsername().equals(username))
                .defaultIfEmpty(false);
    }

    /**
     * Проверка email пользователя на валидность.
     * <p> Проверяем, что email присланный и email в базе не совпадают. </p>
     * @param user данные пользователя из базы
     * @param userUpdateEmailRequestDto данные для обновления пользователя
     * @return true если данные валидны, false если данные не валидны
     */
    private Mono<Boolean> isValidUserEmail(User user, UserUpdateEmailRequestDto userUpdateEmailRequestDto) {
        return Mono.justOrEmpty(userUpdateEmailRequestDto.getEmail())
                .filter(email -> !email.isBlank())
                .map(email -> !email.equals(user.getEmail()))
                .defaultIfEmpty(false);
    }
}