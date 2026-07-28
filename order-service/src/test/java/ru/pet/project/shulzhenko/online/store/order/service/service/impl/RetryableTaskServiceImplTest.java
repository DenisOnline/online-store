package ru.pet.project.shulzhenko.online.store.order.service.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ru.pet.project.shulzhenko.online.store.order.service.configuration.RetryableTaskProperties;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskStatus;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;
import ru.pet.project.shulzhenko.online.store.order.service.mapper.RetryableTaskMapper;
import ru.pet.project.shulzhenko.online.store.order.service.repository.RetryableTaskRepository;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для {@link RetryableTaskServiceImpl}.
 *
 * <p><b>Важно про {@code @Transactional} на unit-уровне:</b> транзакционность
 * (включая {@code Propagation.REQUIRES_NEW}) здесь не тестируется — сервис
 * создаётся напрямую через {@code new RetryableTaskServiceImpl(...)}, без
 * AOP-прокси Spring. Проверяется только бизнес-логика.
 *
 * <p>{@code RetryableTask} создаётся через сеттеры (у сущности есть
 * {@code @AllArgsConstructor}/{@code @NoArgsConstructor}, но без {@code @Builder},
 * а порядок полей all-args конструктора легко перепутать — сеттеры надёжнее).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RetryableTaskServiceImpl — unit тесты")
class RetryableTaskServiceImplTest {

    @Mock
    private RetryableTaskRepository retryableTaskRepository;

    @Mock
    private RetryableTaskMapper retryableTaskMapper;

    @Mock
    private RetryableTaskProperties retryableTaskProperties;

    private RetryableTaskServiceImpl retryableTaskService;

    @BeforeEach
    void setUp() {
        retryableTaskService = new RetryableTaskServiceImpl(
                retryableTaskRepository, retryableTaskMapper, retryableTaskProperties
        );
    }

    private RetryableTask buildTask(RetryableTaskType type, RetryableTaskStatus status, Instant retryTime) {
        RetryableTask task = new RetryableTask();
        task.setType(type);
        task.setStatus(status);
        task.setRetryTime(retryTime);
        return task;
    }

    @Nested
    @DisplayName("createRetryableTask(T payload, RetryableTaskType type)")
    class CreateRetryableTaskTests {

        @Test
        @DisplayName("позитивный: payload мапится в задачу и сохраняется")
        void createRetryableTask_shouldMapAndSaveTask() {
            String payload = "test-payload";
            RetryableTask mappedTask = buildTask(
                    RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION,
                    RetryableTaskStatus.IN_PROGRESS,
                    Instant.now()
            );

            when(retryableTaskMapper.toRetryableTask(payload, RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION))
                    .thenReturn(mappedTask);

            retryableTaskService.createRetryableTask(payload, RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION);

            verify(retryableTaskRepository).save(mappedTask);
        }
    }

    @Nested
    @DisplayName("createRetryableTasks(List<T> payloads, RetryableTaskType type)")
    class CreateRetryableTasksForListOfPayloadsTests {

        @Test
        @DisplayName("позитивный: каждый payload мапится в отдельную задачу с одним типом, все сохраняются одним вызовом")
        void createRetryableTasks_shouldMapEachPayload_andSaveAllAtOnce() {
            String payload1 = "payload-1";
            String payload2 = "payload-2";
            RetryableTask task1 = buildTask(RetryableTaskType.SEND_COMPENSATION_RESERVED_ITEMS_TO_SERVICE_INVENTORY,
                    RetryableTaskStatus.IN_PROGRESS, Instant.now());
            RetryableTask task2 = buildTask(RetryableTaskType.SEND_COMPENSATION_RESERVED_ITEMS_TO_SERVICE_INVENTORY,
                    RetryableTaskStatus.IN_PROGRESS, Instant.now());

            when(retryableTaskMapper.toRetryableTask(payload1, RetryableTaskType.SEND_COMPENSATION_RESERVED_ITEMS_TO_SERVICE_INVENTORY))
                    .thenReturn(task1);
            when(retryableTaskMapper.toRetryableTask(payload2, RetryableTaskType.SEND_COMPENSATION_RESERVED_ITEMS_TO_SERVICE_INVENTORY))
                    .thenReturn(task2);

            retryableTaskService.createRetryableTasks(
                    List.of(payload1, payload2),
                    RetryableTaskType.SEND_COMPENSATION_RESERVED_ITEMS_TO_SERVICE_INVENTORY
            );

            verify(retryableTaskRepository).saveAll(List.of(task1, task2));
        }

        @Test
        @DisplayName("позитивный: пустой список payload'ов -> saveAll вызывается с пустым списком")
        void createRetryableTasks_shouldSaveEmptyList_whenPayloadsListIsEmpty() {
            retryableTaskService.createRetryableTasks(List.of(), RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION);

            verify(retryableTaskRepository).saveAll(List.of());
        }
    }

    @Nested
    @DisplayName("createRetryableTasks(T payload, List<RetryableTaskType> types)")
    class CreateRetryableTasksForListOfTypesTests {

        @Test
        @DisplayName("позитивный: один payload мапится под каждый тип из списка, все сохраняются одним вызовом")
        void createRetryableTasks_shouldMapPayloadForEachType_andSaveAllAtOnce() {
            String payload = "order-created-payload";
            RetryableTask task1 = buildTask(RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION,
                    RetryableTaskStatus.IN_PROGRESS, Instant.now());
            RetryableTask task2 = buildTask(RetryableTaskType.SEND_NOTIFICATION_CREATED_ORDER_TO_SERVICE_NOTIFICATION,
                    RetryableTaskStatus.IN_PROGRESS, Instant.now());

            List<RetryableTaskType> types = List.of(
                    RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION,
                    RetryableTaskType.SEND_NOTIFICATION_CREATED_ORDER_TO_SERVICE_NOTIFICATION
            );

            when(retryableTaskMapper.toRetryableTask(payload, RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION))
                    .thenReturn(task1);
            when(retryableTaskMapper.toRetryableTask(payload, RetryableTaskType.SEND_NOTIFICATION_CREATED_ORDER_TO_SERVICE_NOTIFICATION))
                    .thenReturn(task2);

            retryableTaskService.createRetryableTasks(payload, types);

            verify(retryableTaskRepository).saveAll(List.of(task1, task2));
        }

        @Test
        @DisplayName("позитивный: пустой список типов -> saveAll вызывается с пустым списком")
        void createRetryableTasks_shouldSaveEmptyList_whenTypesListIsEmpty() {
            retryableTaskService.createRetryableTasks("some-payload", List.of());

            verify(retryableTaskRepository).saveAll(List.of());
        }
    }

    @Nested
    @DisplayName("getRetryableTasksForProcessing()")
    class GetRetryableTasksForProcessingTests {

        @Test
        @DisplayName("позитивный: найденные задачи получают обновлённое retryTime и возвращаются")
        void getRetryableTasksForProcessing_shouldUpdateRetryTime_andReturnTasks() {
            int limit = 10;
            long timeoutInSeconds = 30;
            Instant originalRetryTime = Instant.now().minusSeconds(60);

            RetryableTask task1 = buildTask(RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION,
                    RetryableTaskStatus.IN_PROGRESS, originalRetryTime);
            RetryableTask task2 = buildTask(RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION,
                    RetryableTaskStatus.IN_PROGRESS, originalRetryTime);

            when(retryableTaskProperties.getLimit()).thenReturn(limit);
            when(retryableTaskProperties.getTimeoutInSeconds()).thenReturn(timeoutInSeconds);
            when(retryableTaskRepository.findRetryableTaskForProcessing(
                    eq(RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION),
                    any(Instant.class),
                    eq(RetryableTaskStatus.IN_PROGRESS),
                    any(Pageable.class)
            )).thenReturn(List.of(task1, task2));

            Instant beforeCall = Instant.now();
            List<RetryableTask> result = retryableTaskService.getRetryableTasksForProcessing(
                    RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION
            );

            assertThat(result).containsExactly(task1, task2);
            // retryTime должно быть примерно "сейчас + timeoutInSeconds", а не исходным значением
            assertThat(task1.getRetryTime()).isNotEqualTo(originalRetryTime);
            assertThat(task1.getRetryTime()).isAfter(beforeCall.plusSeconds(timeoutInSeconds - 1));
            assertThat(task2.getRetryTime()).isEqualTo(task1.getRetryTime());

            ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
            verify(retryableTaskRepository).findRetryableTaskForProcessing(
                    eq(RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION),
                    any(Instant.class),
                    eq(RetryableTaskStatus.IN_PROGRESS),
                    pageableCaptor.capture()
            );
            assertThat(pageableCaptor.getValue()).isEqualTo(PageRequest.of(0, limit));
        }

        @Test
        @DisplayName("позитивный: подходящих задач нет -> возвращается пустой список без ошибок")
        void getRetryableTasksForProcessing_shouldReturnEmptyList_whenNoTasksFound() {
            when(retryableTaskProperties.getLimit()).thenReturn(10);
            when(retryableTaskRepository.findRetryableTaskForProcessing(
                    any(), any(Instant.class), any(), any(Pageable.class)
            )).thenReturn(List.of());

            List<RetryableTask> result = retryableTaskService.getRetryableTasksForProcessing(
                    RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION
            );

            assertThat(result).isEmpty();
            // timeoutInSeconds не должен запрашиваться, если задач для обновления нет
            verify(retryableTaskProperties, never()).getTimeoutInSeconds();
        }
    }

    @Nested
    @DisplayName("markRetryableTasksAsCompleted()")
    class MarkRetryableTasksAsCompletedTests {

        @Test
        @DisplayName("позитивный: всем переданным задачам выставляется статус SUCCESS, все сохраняются")
        void markRetryableTasksAsCompleted_shouldSetSuccessStatus_forAllTasks() {
            RetryableTask task1 = buildTask(RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION,
                    RetryableTaskStatus.IN_PROGRESS, Instant.now());
            RetryableTask task2 = buildTask(RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION,
                    RetryableTaskStatus.IN_PROGRESS, Instant.now());
            List<RetryableTask> tasks = List.of(task1, task2);

            retryableTaskService.markRetryableTasksAsCompleted(tasks);

            assertThat(task1.getStatus()).isEqualTo(RetryableTaskStatus.SUCCESS);
            assertThat(task2.getStatus()).isEqualTo(RetryableTaskStatus.SUCCESS);
            verify(retryableTaskRepository).saveAll(tasks);
        }

        @Test
        @DisplayName("позитивный: пустой список -> saveAll вызывается с пустым списком, без ошибок")
        void markRetryableTasksAsCompleted_shouldHandleEmptyList() {
            retryableTaskService.markRetryableTasksAsCompleted(List.of());

            verify(retryableTaskRepository).saveAll(List.of());
        }
    }
}