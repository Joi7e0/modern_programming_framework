package ua.edu.catalog.web.view;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

/** Форматування дат для шаблонів: ${@dates.format(c.createdAt)} -> 2026-12-22 11:37 (часовий пояс системи). */
@Component("dates")
public class Dates {

    private final DateTimeFormatter formatter;

    public Dates(Clock clock) {
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(clock.getZone());
    }

    public String format(Instant instant) {
        return instant == null ? "" : formatter.format(instant);
    }
}
