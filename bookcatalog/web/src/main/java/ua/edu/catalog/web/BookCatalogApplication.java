package ua.edu.catalog.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входу. Spring Boot піднімає вбудований Tomcat і автоматично реєструє в ньому
 * DispatcherServlet - єдиний вхід для всіх HTTP-запитів (Front Controller).
 * Лаба 8: сканується також пакет ua.edu.catalog.persistence.config (JPA, репозиторії, адаптери портів) -
 * за назвою пакета, тому web не залежить від persistence під час компіляції.
 */
@SpringBootApplication(scanBasePackages = {"ua.edu.catalog.web", "ua.edu.catalog.persistence.config"})
public class BookCatalogApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookCatalogApplication.class, args);
    }
}
