package ru.pet.project.shulzhenko.online.store.inventory.service.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.pet.project.shulzhenko.online.store.inventory.service.repository.ProcessedEventRepository;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link ProcessedEventServiceImpl}.
 *
 * <p>Это блокирующая (MVC) версия сервиса идемпотентности — в отличие от
 * reactive-аналога в notification-service, здесь метод возвращает {@code boolean}
 * напрямую.
 *
 * <p><b>Важное про реализацию:</b> {@code insertIfNotExists(UUID)} использует
 * {@code INSERT ... ON CONFLICT DO NOTHING}, который при конфликте не бросает
 * исключение, а возвращает {@code 0} затронутых строк. Поэтому идемпотентность
 * проверяется через {@code rowsInserted > 0}, а не через try/catch
 * {@code DataIntegrityViolationException} (это исключение при таком SQL не
 * возникает и было бы мёртвым кодом, если бы использовалось для проверки конфликта).
 *
 * <p><b>Важно про {@code @Transactional} на unit-уровне:</b> как и в остальных
 * сервисах, транзакционность здесь не тестируется — сервис создаётся напрямую
 * через {@code new ProcessedEventServiceImpl(...)}, без AOP-прокси Spring.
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
    @DisplayName("hasCreatedProcessedEvent()")
    class HasCreatedProcessedEventTests {

        @Test
        @DisplayName("позитивный: событие новое, вставлена 1 строка -> возвращается true")
        void hasCreatedProcessedEvent_shouldReturnTrue_whenInsertReturnsOneRow() {
            when(processedEventRepository.insertIfNotExists(EVENT_ID)).thenReturn(1);

            boolean result = processedEventService.hasCreatedProcessedEvent(EVENT_ID);

            assertThat(result).isTrue();
            verify(processedEventRepository).insertIfNotExists(EVENT_ID);
        }

        @Test
        @DisplayName("негативный: конфликт (0 вставленных строк, событие уже обработано) -> возвращается false")
        void hasCreatedProcessedEvent_shouldReturnFalse_whenInsertReturnsZeroRows() {
            when(processedEventRepository.insertIfNotExists(EVENT_ID)).thenReturn(0);

            boolean result = processedEventService.hasCreatedProcessedEvent(EVENT_ID);

            assertThat(result).isFalse();
            verify(processedEventRepository).insertIfNotExists(EVENT_ID);
        }

        @Test
        @DisplayName("негативный: непредвиденная ошибка БД пробрасывается наверх")
        void hasCreatedProcessedEvent_shouldPropagateError_whenUnexpectedExceptionOccurs() {
            doThrow(new RuntimeException("db connection lost"))
                    .when(processedEventRepository).insertIfNotExists(EVENT_ID);

            assertThatThrownBy(() -> processedEventService.hasCreatedProcessedEvent(EVENT_ID))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("db connection lost");
        }
    }
}