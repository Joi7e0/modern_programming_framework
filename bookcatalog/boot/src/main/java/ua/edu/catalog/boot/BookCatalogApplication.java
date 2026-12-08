package ua.edu.catalog.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Точка входу Spring Boot.
 * {@code @SpringBootApplication} = {@code @Configuration} + {@code @EnableAutoConfiguration} + {@code @ComponentScan}:
 * Spring сам знаходить біни в пакеті ua.edu.catalog.boot і підключає автоконфігурацію
 * (Tomcat, Spring MVC, Jackson, DataSource, JdbcTemplate).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class BookCatalogApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookCatalogApplication.class, args);
    }
}
