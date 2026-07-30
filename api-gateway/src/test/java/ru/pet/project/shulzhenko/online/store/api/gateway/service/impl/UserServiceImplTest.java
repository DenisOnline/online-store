package ru.pet.project.shulzhenko.online.store.api.gateway.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserCredentialsRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserUpdateEmailRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.Role;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.User;
import ru.pet.project.shulzhenko.online.store.api.gateway.mapper.UserMapper;
import ru.pet.project.shulzhenko.online.store.api.gateway.repository.UserRepository;
import ru.pet.project.shulzhenko.online.store.api.gateway.security.UserDetailsImpl;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для {@link UserServiceImpl}.
 *
 * <p><b>Предположения о неизвестных сигнатурах</b> (поправьте под реальный проект):
 * <ul>
 *     <li>{@code User} собирается через {@code @Builder} и имеет сеттеры
 *     {@code setPassword/setRole/setEmail} (используются в проде), плюс геттеры.</li>
 *     <li>{@code UserUpdateEmailRequestDto} — record с единственным полем {@code email()}.</li>
 *     <li>{@code UserRepository.existsByUsername(String)} -> {@code Mono<Boolean>}.</li>
 *     <li>{@code UserRepository.delete(User)} -> {@code Mono<Void>}.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceImpl — unit тесты")
class UserServiceImplTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final String USERNAME = "john_doe";
    private static final String RAW_PASSWORD = "raw-password";
    private static final String ENCODED_PASSWORD = "encoded-password";

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    private UserCredentialsRequestDto credentialsDto;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, userMapper, passwordEncoder);
        credentialsDto = new UserCredentialsRequestDto(USERNAME, RAW_PASSWORD);
    }

    @Nested
    @DisplayName("createUser()")
    class CreateUserTests {

        @Test
        @DisplayName("позитивный: username свободен -> пользователь шифруется, получает роль USER и сохраняется")
        void createUser_shouldEncodePasswordAssignRoleAndSave_whenUsernameIsFree() {
            User mappedUser = User.builder().username(USERNAME).build();
            User savedUser = User.builder()
                    .id(USER_ID)
                    .username(USERNAME)
                    .password(ENCODED_PASSWORD)
                    .role(Role.USER)
                    .build();
            UserDtoResponse expectedDto = new UserDtoResponse(USER_ID, USERNAME, null, Role.USER);

            when(userRepository.existsByUsername(USERNAME)).thenReturn(Mono.just(false));
            when(userMapper.toEntity(credentialsDto)).thenReturn(mappedUser);
            when(passwordEncoder.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
            when(userRepository.save(mappedUser)).thenReturn(Mono.just(savedUser));
            when(userMapper.toDto(savedUser)).thenReturn(expectedDto);

            StepVerifier.create(userService.createUser(credentialsDto))
                    .expectNext(expectedDto)
                    .verifyComplete();

            assertThat(mappedUser.getPassword()).isEqualTo(ENCODED_PASSWORD);
            assertThat(mappedUser.getRole()).isEqualTo(Role.USER);
            verify(userRepository).save(mappedUser);
        }

        @Test
        @DisplayName("негативный: username уже занят -> USERNAME_ALREADY_EXISTS, сохранение не выполняется")
        void createUser_shouldFail_whenUsernameAlreadyExists() {
            when(userRepository.existsByUsername(USERNAME)).thenReturn(Mono.just(true));

            StepVerifier.create(userService.createUser(credentialsDto))
                    .expectErrorMatches(ex -> ex instanceof UserException
                                              && ((UserException) ex).getErrorType() == ErrorType.USERNAME_ALREADY_EXISTS)
                    .verify();

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("негативный: ошибка сохранения пробрасывается наверх")
        void createUser_shouldPropagateError_whenSaveFails() {
            User mappedUser = User.builder().username(USERNAME).build();

            when(userRepository.existsByUsername(USERNAME)).thenReturn(Mono.just(false));
            when(userMapper.toEntity(credentialsDto)).thenReturn(mappedUser);
            when(passwordEncoder.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
            when(userRepository.save(mappedUser)).thenReturn(Mono.error(new RuntimeException("db error")));

            StepVerifier.create(userService.createUser(credentialsDto))
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("db error"))
                    .verify();
        }
    }

    @Nested
    @DisplayName("me()")
    class MeTests {

        @Test
        @DisplayName("позитивный: пользователь найден -> возвращается DTO")
        void me_shouldReturnDto_whenUserExists() {
            UserDetailsImpl userDetails = mock(UserDetailsImpl.class);
            when(userDetails.getUsername()).thenReturn(USERNAME);

            User user = User.builder().id(USER_ID).username(USERNAME).build();
            UserDtoResponse dto = new UserDtoResponse(USER_ID, USERNAME, "john@example.com", Role.USER);

            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(userMapper.toDto(user)).thenReturn(dto);

            StepVerifier.create(userService.me(userDetails))
                    .expectNext(dto)
                    .verifyComplete();
        }

        @Test
        @DisplayName("негативный: пользователь не найден -> NOT_FOUND_USERNAME")
        void me_shouldFail_whenUserNotFound() {
            UserDetailsImpl userDetails = mock(UserDetailsImpl.class);
            when(userDetails.getUsername()).thenReturn(USERNAME);
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.empty());

            StepVerifier.create(userService.me(userDetails))
                    .expectErrorMatches(ex -> ex instanceof UserException
                                              && ((UserException) ex).getErrorType() == ErrorType.NOT_FOUND_USERNAME)
                    .verify();
        }
    }

    @Nested
    @DisplayName("findAllUsers()")
    class FindAllUsersTests {

        @Test
        @DisplayName("позитивный: репозиторий возвращает пользователей -> все мапятся в DTO")
        void findAllUsers_shouldReturnMappedUsers() {
            User user1 = User.builder().id(UUID.randomUUID()).username("user1").build();
            User user2 = User.builder().id(UUID.randomUUID()).username("user2").build();
            UserDtoResponse dto1 = new UserDtoResponse(user1.getId(), "user1", null, Role.USER);
            UserDtoResponse dto2 = new UserDtoResponse(user2.getId(), "user2", null, Role.USER);

            when(userRepository.findAll()).thenReturn(Flux.just(user1, user2));
            when(userMapper.toDto(user1)).thenReturn(dto1);
            when(userMapper.toDto(user2)).thenReturn(dto2);

            StepVerifier.create(userService.findAllUsers())
                    .expectNext(dto1, dto2)
                    .verifyComplete();
        }

        @Test
        @DisplayName("позитивный: пустой репозиторий -> пустой Flux без ошибок")
        void findAllUsers_shouldReturnEmptyFlux_whenNoUsers() {
            when(userRepository.findAll()).thenReturn(Flux.empty());

            StepVerifier.create(userService.findAllUsers())
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("findUserById()")
    class FindUserByIdTests {

        @Test
        @DisplayName("позитивный: пользователь найден -> DTO возвращается")
        void findUserById_shouldReturnDto_whenUserExists() {
            User user = User.builder().id(USER_ID).username(USERNAME).build();
            UserDtoResponse dto = new UserDtoResponse(USER_ID, USERNAME, null, Role.USER);

            when(userRepository.findById(USER_ID)).thenReturn(Mono.just(user));
            when(userMapper.toDto(user)).thenReturn(dto);

            StepVerifier.create(userService.findUserById(USER_ID))
                    .expectNext(dto)
                    .verifyComplete();
        }

        @Test
        @DisplayName("негативный: пользователь не найден -> NO_SUCH_USER_BY_UUID")
        void findUserById_shouldFail_whenUserNotFound() {
            when(userRepository.findById(USER_ID)).thenReturn(Mono.empty());

            StepVerifier.create(userService.findUserById(USER_ID))
                    .expectErrorMatches(ex -> ex instanceof UserException
                                              && ((UserException) ex).getErrorType() == ErrorType.NO_SUCH_USER_BY_UUID)
                    .verify();
        }
    }

    @Nested
    @DisplayName("updateEmailUserById()")
    class UpdateEmailUserByIdTests {

        @Test
        @DisplayName("позитивный: новый email отличается от текущего -> обновляется и сохраняется")
        void updateEmailUserById_shouldUpdateEmail_whenNewEmailDiffers() {
            User existing = User.builder().id(USER_ID).username(USERNAME).email("old@example.com").build();
            UserUpdateEmailRequestDto updateDto = new UserUpdateEmailRequestDto("new@example.com");
            UserDtoResponse responseDto = new UserDtoResponse(USER_ID, USERNAME, "new@example.com", Role.USER);

            when(userRepository.findById(USER_ID)).thenReturn(Mono.just(existing));
            when(userRepository.save(existing)).thenReturn(Mono.just(existing));
            when(userMapper.toDto(existing)).thenReturn(responseDto);

            StepVerifier.create(userService.updateEmailUserById(USER_ID, updateDto))
                    .expectNext(responseDto)
                    .verifyComplete();

            assertThat(existing.getEmail()).isEqualTo("new@example.com");
        }

        @Test
        @DisplayName("негативный: пользователь не найден -> NO_SUCH_USER_BY_UUID")
        void updateEmailUserById_shouldFail_whenUserNotFound() {
            UserUpdateEmailRequestDto updateDto = new UserUpdateEmailRequestDto("new@example.com");
            when(userRepository.findById(USER_ID)).thenReturn(Mono.empty());

            StepVerifier.create(userService.updateEmailUserById(USER_ID, updateDto))
                    .expectErrorMatches(ex -> ex instanceof UserException
                                              && ((UserException) ex).getErrorType() == ErrorType.NO_SUCH_USER_BY_UUID)
                    .verify();

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("негативный: новый email совпадает с текущим -> ошибка, сохранение не выполняется")
        void updateEmailUserById_shouldFail_whenEmailIsUnchanged() {
            User existing = User.builder().id(USER_ID).username(USERNAME).email("same@example.com").build();
            UserUpdateEmailRequestDto updateDto = new UserUpdateEmailRequestDto("same@example.com");

            when(userRepository.findById(USER_ID)).thenReturn(Mono.just(existing));

            StepVerifier.create(userService.updateEmailUserById(USER_ID, updateDto))
                    .expectErrorMatches(ex -> ex instanceof UserException
                                              && ((UserException) ex).getErrorType() == ErrorType.USERNAME_ALREADY_EXISTS)
                    .verify();

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("негативный: пустой email в запросе -> ошибка, сохранение не выполняется")
        void updateEmailUserById_shouldFail_whenEmailIsBlank() {
            User existing = User.builder().id(USER_ID).username(USERNAME).email("current@example.com").build();
            UserUpdateEmailRequestDto updateDto = new UserUpdateEmailRequestDto("");

            when(userRepository.findById(USER_ID)).thenReturn(Mono.just(existing));

            StepVerifier.create(userService.updateEmailUserById(USER_ID, updateDto))
                    .expectErrorMatches(ex -> ex instanceof UserException
                                              && ((UserException) ex).getErrorType() == ErrorType.USERNAME_ALREADY_EXISTS)
                    .verify();

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("негативный: ошибка сохранения пробрасывается наверх")
        void updateEmailUserById_shouldPropagateError_whenSaveFails() {
            User existing = User.builder().id(USER_ID).username(USERNAME).email("old@example.com").build();
            UserUpdateEmailRequestDto updateDto = new UserUpdateEmailRequestDto("new@example.com");

            when(userRepository.findById(USER_ID)).thenReturn(Mono.just(existing));
            when(userRepository.save(existing)).thenReturn(Mono.error(new RuntimeException("db error")));

            StepVerifier.create(userService.updateEmailUserById(USER_ID, updateDto))
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("db error"))
                    .verify();
        }
    }

    @Nested
    @DisplayName("deleteUserById()")
    class DeleteUserByIdTests {

        @Test
        @DisplayName("позитивный: пользователь найден -> удаляется")
        void deleteUserById_shouldDelete_whenUserExists() {
            User existing = User.builder().id(USER_ID).username(USERNAME).build();

            when(userRepository.findById(USER_ID)).thenReturn(Mono.just(existing));
            when(userRepository.delete(existing)).thenReturn(Mono.empty());

            StepVerifier.create(userService.deleteUserById(USER_ID))
                    .verifyComplete();

            verify(userRepository).delete(existing);
        }

        @Test
        @DisplayName("негативный: пользователь не найден -> NO_SUCH_USER_BY_UUID, удаление не выполняется")
        void deleteUserById_shouldFail_whenUserNotFound() {
            when(userRepository.findById(USER_ID)).thenReturn(Mono.empty());

            StepVerifier.create(userService.deleteUserById(USER_ID))
                    .expectErrorMatches(ex -> ex instanceof UserException
                                              && ((UserException) ex).getErrorType() == ErrorType.NO_SUCH_USER_BY_UUID)
                    .verify();

            verify(userRepository, never()).delete(any());
        }

        @Test
        @DisplayName("негативный: ошибка удаления пробрасывается наверх")
        void deleteUserById_shouldPropagateError_whenDeleteFails() {
            User existing = User.builder().id(USER_ID).username(USERNAME).build();

            when(userRepository.findById(USER_ID)).thenReturn(Mono.just(existing));
            when(userRepository.delete(existing)).thenReturn(Mono.error(new RuntimeException("db error")));

            StepVerifier.create(userService.deleteUserById(USER_ID))
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("db error"))
                    .verify();
        }
    }

    @Nested
    @DisplayName("isAccountOwner()")
    class IsAccountOwnerTests {

        @Test
        @DisplayName("позитивный: username совпадает с владельцем -> true")
        void isAccountOwner_shouldReturnTrue_whenUsernameMatches() {
            User user = User.builder().id(USER_ID).username(USERNAME).build();
            when(userRepository.findById(USER_ID)).thenReturn(Mono.just(user));

            StepVerifier.create(userService.isAccountOwner(USER_ID, USERNAME))
                    .expectNext(true)
                    .verifyComplete();
        }

        @Test
        @DisplayName("негативный: username не совпадает -> false")
        void isAccountOwner_shouldReturnFalse_whenUsernameDoesNotMatch() {
            User user = User.builder().id(USER_ID).username("someone_else").build();
            when(userRepository.findById(USER_ID)).thenReturn(Mono.just(user));

            StepVerifier.create(userService.isAccountOwner(USER_ID, USERNAME))
                    .expectNext(false)
                    .verifyComplete();
        }

        @Test
        @DisplayName("негативный: пользователь не найден -> false")
        void isAccountOwner_shouldReturnFalse_whenUserNotFound() {
            when(userRepository.findById(USER_ID)).thenReturn(Mono.empty());

            StepVerifier.create(userService.isAccountOwner(USER_ID, USERNAME))
                    .expectNext(false)
                    .verifyComplete();
        }

        @Test
        @DisplayName("негативный: id равен null -> false, репозиторий не запрашивается")
        void isAccountOwner_shouldReturnFalse_whenIdIsNull() {
            StepVerifier.create(userService.isAccountOwner(null, USERNAME))
                    .expectNext(false)
                    .verifyComplete();

            verify(userRepository, never()).findById((UUID) any());
        }
    }
}