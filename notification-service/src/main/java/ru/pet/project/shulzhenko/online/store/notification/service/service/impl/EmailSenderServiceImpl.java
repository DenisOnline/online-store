package ru.pet.project.shulzhenko.online.store.notification.service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.notification.service.service.EmailSenderService;
import ru.pet.project.shulzhenko.online.store.notification.service.template.EmailMessage;

/**
 * Сервис отправки email сообщений.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailSenderServiceImpl implements EmailSenderService {

    @Value("${spring.mail.username}")
    private String from;

    private final JavaMailSender mailSender;

    @Override
    public Mono<Void> send(EmailMessage message) {
        return Mono.fromRunnable(() -> {
            log.info("Отправка на email {}", message.getTo().toLowerCase().trim());
            SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
            simpleMailMessage.setFrom(from);
            simpleMailMessage.setTo(message.getTo().toLowerCase().trim());
            simpleMailMessage.setSubject(message.getSubject());
            simpleMailMessage.setText(message.getText());
            mailSender.send(simpleMailMessage);
            log.info("Email отправлен по адресу: {}", message.getTo());
        });
    }
}