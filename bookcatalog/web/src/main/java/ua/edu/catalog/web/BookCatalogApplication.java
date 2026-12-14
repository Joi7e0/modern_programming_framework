package ua.edu.catalog.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входу. Spring Boot піднімає вбудований Tomcat і автоматично реєструє в ньому
 * DispatcherServlet - єдиний вхід для всіх HTTP-запитів (Front Controller).
 */
@SpringBootApplication
public class BookCatalogApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookCatalogApplication.class, args);
    }
}
