package ua.edu.traveler.config;

import java.time.ZoneId;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Налаштування traveler.* з application.yaml. */
@ConfigurationProperties("traveler")
public record TravelerProperties(ZoneId zone, int pageSize) {
}
