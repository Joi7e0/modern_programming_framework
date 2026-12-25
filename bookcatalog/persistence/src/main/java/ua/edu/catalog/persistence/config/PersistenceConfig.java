package ua.edu.catalog.persistence.config;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Налаштування шару persistence: де шукати сутності, репозиторії Spring Data і адаптери портів.
 * Модуль web знаходить цей клас скануванням пакета ua.edu.catalog.persistence (без залежності під час компіляції).
 */
@Configuration
@EntityScan("ua.edu.catalog.persistence.entity")
@EnableJpaRepositories("ua.edu.catalog.persistence.repository")
@ComponentScan("ua.edu.catalog.persistence.adapter")
public class PersistenceConfig {
}
