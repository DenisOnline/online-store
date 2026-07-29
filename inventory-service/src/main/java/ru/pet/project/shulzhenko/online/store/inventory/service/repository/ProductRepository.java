package ru.pet.project.shulzhenko.online.store.inventory.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.pet.project.shulzhenko.online.store.inventory.service.entity.Product;

import java.util.UUID;

/**
 *  Репозиторий для работы с продуктами
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

}