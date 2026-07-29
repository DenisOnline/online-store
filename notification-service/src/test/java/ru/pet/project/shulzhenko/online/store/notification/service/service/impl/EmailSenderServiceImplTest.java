package ru.pet.project.shulzhenko.online.store.notification.service.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.test.StepVerifier;
import ru.pet.project.shulzhenko.online.store.notification.service.template.EmailMessage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для {@link EmailSenderServiceImpl}.
 *
 * <p><b>Важно про потоковую модель:</b> {@code Mono.fromRunnable(...)} без
 * {@code subscribeOn(...)} выполняет переданный код <b>синхронно, на потоке подписчика</b>.
 * Значит вызов {@code mailSender.send(...)} произойдёт прямо в момент вызова
 * {@code StepVerifier.create(...).verify()} — никакой реальной асинхронности тут нет,
 * несмотря на реактивный тип возврата. Это стоит иметь в виду и в проде: если
 * {@code JavaMailSender.send(...)} блокирующий (а он блокирующий, т.к. это обычный
 * SMTP-клиент), он будет выполняться на event-loop потоке вызывающего кода, если
 * вызывающий код тоже не позаботится о {@code subscribeOn(Schedulers.boundedElastic())}.
 *
 * <p><b>Предположение</b> о структуре {@code EmailMessage}: класс/record с полями
 * {@code to}, {@code subject}, {@code text} и геттерами {@code getTo()/getSubject()/getText()}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EmailSenderServiceImpl — unit тесты")
class EmailSenderServiceImplTest {

    private static final String FROM_ADDRESS = "no-reply@online-store.pet";

    @Mock
    private JavaMailSender mailSender;

    private EmailSenderServiceImpl emailSenderService;

    @BeforeEach
    void setUp() {
        emailSenderService = new EmailSenderServiceImpl(mailSender);
        ReflectionTestUtils.setField(emailSenderService, "from", FROM_ADDRESS);
    }

    @Nested
    @DisplayName("send()")
    class SendTests {

        @Test
        @DisplayName("позитивный: письмо формируется корректно и передаётся в JavaMailSender")
        void send_shouldBuildAndSendMessage_withCorrectFields() {
            EmailMessage message = EmailMessage.builder()
                    .to("User@Example.com")
                    .subject("Добро пожаловать")
                    .text("Спасибо за регистрацию")
                    .build();

            StepVerifier.create(emailSenderService.send(message))
                    .verifyComplete();

            ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
            verify(mailSender, times(1)).send(captor.capture());

            SimpleMailMessage sent = captor.getValue();
            assertThat(sent.getFrom()).isEqualTo(FROM_ADDRESS);
            assertThat(sent.getTo()).containsExactly("user@example.com");
            assertThat(sent.getSubject()).isEqualTo("Добро пожаловать");
            assertThat(sent.getText()).isEqualTo("Спасибо за регистрацию");
        }

        @Test
        @DisplayName("позитивный: email получателя приводится к нижнему регистру и обрезается от пробелов")
        void send_shouldNormalizeRecipientEmail() {
            EmailMessage messyMessage = EmailMessage.builder()
                    .to("  Someone@Mail.RU  ")
                    .subject("Тема")
                    .text("Текст")
                    .build();

            StepVerifier.create(emailSenderService.send(messyMessage))
                    .verifyComplete();

            ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
            verify(mailSender).send(captor.capture());

            assertThat(captor.getValue().getTo()).containsExactly("someone@mail.ru");
        }

        @Test
        @DisplayName("негативный: JavaMailSender бросает исключение -> ошибка пробрасывается через Mono")
        void send_shouldPropagateError_whenMailSenderFails() {
            EmailMessage message = EmailMessage.builder()
                    .to("user@example.com")
                    .subject("Тема")
                    .text("Текст")
                    .build();

            doThrow(new MailSendException("SMTP недоступен"))
                    .when(mailSender).send(org.mockito.ArgumentMatchers.any(SimpleMailMessage.class));

            StepVerifier.create(emailSenderService.send(message))
                    .expectErrorMatches(ex -> ex instanceof MailSendException
                                              && ex.getMessage().contains("SMTP недоступен"))
                    .verify();
        }

        @Test
        @DisplayName("негативный: при ошибке письмо всё равно было отправлено ровно один раз (без повторных попыток)")
        void send_shouldNotRetry_whenMailSenderFails() {
            EmailMessage message = EmailMessage.builder()
                    .to("user@example.com")
                    .subject("Тема")
                    .text("Текст")
                    .build();

            doThrow(new MailSendException("SMTP недоступен"))
                    .when(mailSender).send(org.mockito.ArgumentMatchers.any(SimpleMailMessage.class));

            StepVerifier.create(emailSenderService.send(message))
                    .expectError(MailSendException.class)
                    .verify();

            verify(mailSender, times(1)).send(org.mockito.ArgumentMatchers.any(SimpleMailMessage.class));
        }
    }
}