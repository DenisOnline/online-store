package ru.pet.project.shulzhenko.online.store.order.service.dto.payload;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderCreatedPayload {
    private UUID orderId;
    private UUID userId;
    private BigDecimal totalPrice;
    private LocalDateTime createdAt;
    private List<OrderItemPayload> items;
}