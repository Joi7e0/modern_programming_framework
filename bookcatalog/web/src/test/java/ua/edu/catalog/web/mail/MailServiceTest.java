package ua.edu.catalog.web.mail;

import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.javamail.JavaMailSender;
import ua.edu.catalog.core.model.Book;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Шаблон листа (FreeMarker) і MailService без справжнього SMTP: JavaMailSender підмінено Mockito. */
class MailServiceTest {

    private static final String URL = "http://localhost:8080/books";
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-20T14:05:00Z"), ZoneId.of("Europe/Kyiv"));

    private final EmailTemplateProcessor processor =
            new EmailTemplateProcessor(new EmailFreemarkerConfig().freemarkerEmailConfig());

    private static final Book OLD = new Book(33, "Енеїда", "Іван Котляревський", 1798, "Бурлескна поема");
    private static final Book NEW = new Book(11, "Clean Code", "Robert C. Martin", 2008, null);

    private String render(Book b) {
        return processor.process(MailService.TEMPLATE,
                MailService.model(b, LocalDateTime.of(2026, 12, 20, 16, 5), URL));
    }

    @Test
    void oldBookIsMarkedAsRare() {
        String html = render(OLD);
        assertTrue(html.contains("Енеїда"));
        assertTrue(html.contains("Рік видання:</b> 1798"));
        assertTrue(html.contains("Раритетне видання!"));
        assertTrue(html.contains("Додано: 2026-12-20 16:05"));
        assertTrue(html.contains("raw.githubusercontent.com"));
        assertTrue(html.contains("BookApp &copy; 2026"));
    }

    @Test
    void newBookIsNotRare() {
        String html = render(NEW);
        assertFalse(html.contains("Раритетне видання!"));
        assertFalse(html.contains("Бурлескна"));
    }

    @Test
    void valuesAreHtmlEscaped() {
        String html = render(new Book(1, "<b>Hack</b>", "A & B", 2001, null));
        assertTrue(html.contains("&lt;b&gt;Hack&lt;/b&gt;"));
        assertTrue(html.contains("A &amp; B"));
    }

    @Test
    void sendsHtmlMessage() throws Exception {
        JavaMailSender sender = mock(JavaMailSender.class);
        when(sender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        MailService service = new MailService(sender, processor, CLOCK, "me@gmail.com", "to@gmail.com", URL);

        assertTrue(service.sendNewBookEmail(OLD));

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(captor.capture());
        MimeMessage sent = captor.getValue();
        assertEquals(MailService.SUBJECT, sent.getSubject());
        assertEquals("to@gmail.com", ((InternetAddress) sent.getAllRecipients()[0]).getAddress());
        assertEquals("me@gmail.com", ((InternetAddress) sent.getFrom()[0]).getAddress());
    }

    @Test
    void disabledWithoutSettings() {
        JavaMailSender sender = mock(JavaMailSender.class);
        MailService service = new MailService(sender, processor, CLOCK, "", "", URL);

        assertFalse(service.sendNewBookEmail(OLD));
        verify(sender, never()).send(any(MimeMessage.class));
    }

    @Test
    void smtpErrorIsReported() {
        JavaMailSender sender = mock(JavaMailSender.class);
        when(sender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        doThrow(new MailAuthenticationException("535 Username and Password not accepted"))
                .when(sender).send(any(MimeMessage.class));
        MailService service = new MailService(sender, processor, CLOCK, "me@gmail.com", "to@gmail.com", URL);

        assertThrows(RuntimeException.class, () -> service.sendNewBookEmail(OLD));
    }
}
