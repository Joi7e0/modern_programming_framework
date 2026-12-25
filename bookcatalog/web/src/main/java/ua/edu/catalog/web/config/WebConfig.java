package ua.edu.catalog.web.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import ua.edu.catalog.web.http.RequestLogInterceptor;

/**
 * Конфігурація Spring MVC.
 * {@code @EnableWebMvc} вмикає анотаційний режим MVC і вимикає автоконфігурацію MVC від Spring Boot,
 * тому статичні файли і перехоплювачі налаштовуємо тут. Шаблони Thymeleaf знаходить
 * ThymeleafViewResolver (його створює автоконфігурація Thymeleaf).
 */
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = {"ua.edu.catalog.web.controller", "ua.edu.catalog.web.http"})
public class WebConfig implements WebMvcConfigurer {

    private final RequestLogInterceptor requestLogInterceptor;

    public WebConfig(RequestLogInterceptor requestLogInterceptor) {
        this.requestLogInterceptor = requestLogInterceptor;
    }

    /** Логування кожного запиту до контролерів. */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestLogInterceptor).addPathPatterns("/**").excludePathPatterns("/css/**");
    }

    /** Статичні файли (CSS) з src/main/resources/static. */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/css/**").addResourceLocations("classpath:/static/css/");
    }

    /** Головна сторінка веде на список книг. */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", "/books");
    }
}
