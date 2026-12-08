package ua.edu.catalog.boot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import ua.edu.catalog.core.page.PageRequest;

/**
 * Власні параметри застосунку з application.yaml (префікс catalog).
 * Spring сам створює цей об'єкт і заповнює поля з конфігурації.
 */
@ConfigurationProperties(prefix = "catalog")
public record CatalogProperties(
        @DefaultValue("Book catalog") String title,
        @DefaultValue("") String owner,
        @DefaultValue("10") int defaultPageSize) {

    public CatalogProperties {
        if (defaultPageSize < 1 || defaultPageSize > PageRequest.MAX_SIZE) {
            throw new IllegalArgumentException(
                    "catalog.default-page-size must be between 1 and " + PageRequest.MAX_SIZE);
        }
    }
}
