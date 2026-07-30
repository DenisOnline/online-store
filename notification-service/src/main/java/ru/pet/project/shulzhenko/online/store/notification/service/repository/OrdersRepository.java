package ru.pet.project.shulzhenko.online.store.notification.service.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.Order;

import java.util.UUID;

/**
 * Репозиторий для работы с заказами
 */
@Repository
public interface OrdersRepository extends ReactiveCrudRepository<Order, UUID> {

    /**
     * Поиск заказов по идентификатору
     * @param orderId идентификатор заказа
     * @return поток заказов
     */
    Flux<Order> findByOrderId(UUID orderId);

    /**
     * Поиск заказов по идентификатору пользователя
     * @param userId идентификатор пользователя
     * @return поток заказов
     */
    Flux<Order> findByUserId(UUID userId);
}