package ru.pet.project.shulzhenko.online.store.order.service.dto.payload;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderCreationErrorPayload {
    private UUID userId;
    private BigDecimal totalPrice;
}