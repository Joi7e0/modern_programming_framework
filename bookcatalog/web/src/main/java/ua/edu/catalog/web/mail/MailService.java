package ua.edu.catalog.web.mail;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import ua.edu.catalog.core.model.Book;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Формує HTML-лист про нову книгу (FreeMarker) і надсилає його через SMTP Gmail (JavaMailSender).
 * Логін, пароль і адресат беруться зі змінних середовища (файл mail.local.bat, не в git).
 */
@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    static final String SUBJECT = "Нова книга в каталозі";
    static final String TEMPLATE = "new_book.ftl";
    private static final DateTimeFormatter ADDED_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JavaMailSender mailSender;
    private final EmailTemplateProcessor templateProcessor;
    private final Clock clock;
    private final String from;
    private final String to;
    private final String catalogUrl;

    public MailService(JavaMailSender mailSender,
                       EmailTemplateProcessor templateProcessor,
                       Clock clock,
                       @Value("${spring.mail.username:}") String from,
                       @Value("${catalog.mail.to:}") String to,
                       @Value("${catalog.mail.catalog-url:http://localhost:8080/books}") String catalogUrl) {
        this.mailSender = mailSender;
        this.templateProcessor = templateProcessor;
        this.clock = clock;
        this.from = from;
        this.to = to;
        this.catalogUrl = catalogUrl;
    }

    /** Чи задано пошту відправника і адресата. */
    public boolean isEnabled() {
        return !from.isBlank() && !to.isBlank();
    }

    /**
     * Надсилає лист про нову книгу.
     *
     * @return false, якщо надсилання вимкнено (немає налаштувань пошти)
     * @throws RuntimeException якщо SMTP-сервер відмовив (пароль, мережа тощо)
     */
    public boolean sendNewBookEmail(Book book) {
        if (!isEnabled()) {
            log.info("Mail disabled: set MAIL_USERNAME, MAIL_PASSWORD and MAIL_TO (mail.local.bat). Book id={}", book.id());
            return false;
        }
        String html = templateProcessor.process(TEMPLATE, model(book, LocalDateTime.now(clock), catalogUrl));

        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, "UTF-8");
            helper.setTo(to);
            helper.setSubject(SUBJECT);
            helper.setText(html, true);
            // Gmail все одно ставить адресу облікового запису; тут додаємо лише ім'я відправника
            helper.setFrom(from, "BookApp");

            long start = System.nanoTime();
            mailSender.send(message);
            log.info("New-book e-mail sent to {} (book id={}, {} ms)", to, book.id(),
                    (System.nanoTime() - start) / 1_000_000);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Email sending failed", e);
        }
    }

    /** Дані для шаблону new_book.ftl. Рік і дата - вже рядки, щоб FreeMarker не форматував їх як числа (1,798). */
    static Map<String, Object> model(Book book, LocalDateTime added, String catalogUrl) {
        Map<String, Object> model = new HashMap<>();
        model.put("title", book.title());
        model.put("author", book.author());
        model.put("year", String.valueOf(book.year()));
        model.put("description", book.description());
        model.put("added", added.format(ADDED_FORMAT));
        model.put("copyrightYear", String.valueOf(added.getYear()));
        model.put("catalogUrl", catalogUrl);
        return model;
    }
}
