package ru.pet.project.shulzhenko.online.store.order.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.pet.project.shulzhenko.online.store.order.service.entity.Order;

import java.util.List;
import java.util.UUID;

/**
 * Репозиторий для работы с заказами
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {



}