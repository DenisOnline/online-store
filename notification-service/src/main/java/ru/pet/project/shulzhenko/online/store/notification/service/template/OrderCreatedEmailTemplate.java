package ru.pet.project.shulzhenko.online.store.notification.service.template;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.NotificationCreatedEvent;
import ru.pet.project.shulzhenko.online.store.notification.service.grpc.UserGrpsClient;

/**
 * Сообщение о создании заказа
 */
@Component
@RequiredArgsConstructor
public class OrderCreatedEmailTemplate implements EmailTemplate<NotificationCreatedEvent> {

    private final UserGrpsClient userGrpsClient;

    @Override
    public Class<NotificationCreatedEvent> getEventClass() {
        return NotificationCreatedEvent.class;
    }

    @Override
    public Mono<EmailMessage> buildMessage(NotificationCreatedEvent event) {
        return userGrpsClient.getUserEmailByUserId(event.getUserId())
                .map(email -> EmailMessage.builder()
                        .to(email)
                        .subject("Создан новый заказ")
                        .text(String.format(
                                        """
                                                Заказ %s успешно создан.

                                                Сумма заказа: %s деревянных
                                                Количество товаров: %s

                                                Спасибо за покупку, пупсик ❤️
                                                """,
                                        event.getOrderId(),
                                        event.getTotalPrice(),
                                        event.getQuantity()
                                )
                        )
                        .build());
    }
}