package ru.pet.project.shulzhenko.online.store.notification.service.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.pet.project.shulzhenko.online.store.notification.service.repository.ProcessedEventRepository;

import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link ProcessedEventServiceImpl}.
 *
 * <p>Класс реализует паттерн идемпотентности для обработки Kafka-событий
 * (защита от повторной обработки одного и того же {@code eventId} при
 * redelivery/ретраях). Ключевая гарантия — при гонке (два потребителя пытаются
 * обработать одно и то же событие одновременно) только один должен получить
 * {@code true}, остальные — {@code false}. На unit-уровне этот сценарий
 * гонки не воспроизвести (это ответственность реального UNIQUE-constraint'а
 * в БД, проверяется в интеграционном тесте) — здесь тестируется только то,
 * что метод корректно транслирует результат репозитория в {@code Boolean}.
 *
 * <p><b>Предположение</b>: {@code insertIfNotExists(UUID)} возвращает
 * {@code Mono<UUID>} — эмитит вставленный id при успешной вставке и остаётся
 * пустым, если запись с таким id уже существует (характерно для реализации
 * через {@code INSERT ... ON CONFLICT DO NOTHING RETURNING id} в R2DBC).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProcessedEventServiceImpl — unit тесты")
class ProcessedEventServiceImplTest {

    private static final UUID EVENT_ID = UUID.randomUUID();

    @Mock
    private ProcessedEventRepository processedEventRepository;

    private ProcessedEventServiceImpl processedEventService;

    @BeforeEach
    void setUp() {
        processedEventService = new ProcessedEventServiceImpl(processedEventRepository);
    }

    @Nested
    @DisplayName("tryMarkAsProcessed()")
    class TryMarkAsProcessedTests {

        @Test
        @DisplayName("позитивный: событие ещё не обработано -> вставка проходит, возвращается true")
        void tryMarkAsProcessed_shouldReturnTrue_whenEventIsNew() {
            when(processedEventRepository.insertIfNotExists(EVENT_ID)).thenReturn(Mono.just(EVENT_ID));

            StepVerifier.create(processedEventService.tryMarkAsProcessed(EVENT_ID))
                    .expectNext(true)
                    .verifyComplete();

            verify(processedEventRepository).insertIfNotExists(EVENT_ID);
        }

        @Test
        @DisplayName("негативный: событие уже обработано ранее -> вставка не происходит, возвращается false")
        void tryMarkAsProcessed_shouldReturnFalse_whenEventAlreadyProcessed() {
            when(processedEventRepository.insertIfNotExists(EVENT_ID)).thenReturn(Mono.empty());

            StepVerifier.create(processedEventService.tryMarkAsProcessed(EVENT_ID))
                    .expectNext(false)
                    .verifyComplete();
        }

        @Test
        @DisplayName("негативный: ошибка репозитория (например, БД недоступна) пробрасывается наверх")
        void tryMarkAsProcessed_shouldPropagateError_whenRepositoryFails() {
            when(processedEventRepository.insertIfNotExists(EVENT_ID))
                    .thenReturn(Mono.error(new RuntimeException("db connection lost")));

            StepVerifier.create(processedEventService.tryMarkAsProcessed(EVENT_ID))
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("db connection lost"))
                    .verify();
        }
    }
}