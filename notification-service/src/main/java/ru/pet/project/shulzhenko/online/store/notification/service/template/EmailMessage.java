package ru.pet.project.shulzhenko.online.store.notification.service.template;

import lombok.Builder;
import lombok.Getter;

/**
 * Сообщение для отправки на почту
 */
@Builder
@Getter
public class EmailMessage {
    /**
     * Адресат сообщения
     */
    private String to;

    /**
     * Тема сообщения
     */
    private String subject;

    /**
     * Содержимое сообщения
     */
    private String text;
}