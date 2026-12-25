package ua.edu.catalog.persistence;

import org.springframework.boot.SpringBootConfiguration;

/**
 * Опорна конфігурація лише для тестів модуля: @DataJpaTest шукає @SpringBootConfiguration вгору по пакетах.
 * Сутності, репозиторії й адаптери підключає PersistenceConfig (так само, як у застосунку web).
 */
@SpringBootConfiguration
public class PersistenceTestApplication {
}
