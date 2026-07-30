package ru.pet.project.shulzhenko.online.store.notification.service.template;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.OrderCreationErrorEvent;
import ru.pet.project.shulzhenko.online.store.notification.service.grpc.UserGrpsClient;

/**
 * Сообщение об ошибке при создании заказа
 */
@Component
@RequiredArgsConstructor
public class OrderCreationErrorEmailTemplate implements EmailTemplate<OrderCreationErrorEvent> {

    private final UserGrpsClient userGrpsClient;

    @Override
    public Class<OrderCreationErrorEvent> getEventClass() {
        return OrderCreationErrorEvent.class;
    }

    @Override
    public Mono<EmailMessage> buildMessage(OrderCreationErrorEvent event) {
        return userGrpsClient.getUserEmailByUserId(event.getUserId())
                .map(email -> EmailMessage.builder()
                        .to(email)
                        .subject("Ошибка при создании заказа")
                        .text(String.format(
                                        """
                                                К сожалению, произошла ошибка при создании заказа :(

                                                Сумма заказа: %s деревянны

                                                Попробуйте повторить оформление позже.
                                                """,
                                        event.getTotalPrice()
                                )
                        )
                        .build());
    }
}