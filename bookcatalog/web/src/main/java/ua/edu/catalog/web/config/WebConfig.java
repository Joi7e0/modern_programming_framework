package ua.edu.catalog.web.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import ua.edu.catalog.web.http.RequestLogInterceptor;

/**
 * Конфігурація Spring MVC.
 * {@code @EnableWebMvc} вмикає анотаційний режим MVC: Spring реєструє HandlerMapping для
 * {@code @RequestMapping}, адаптери викликів контролерів і конвертери JSON.
 * Увага: з {@code @EnableWebMvc} автоконфігурація MVC від Spring Boot вимикається,
 * тому все потрібне (перехоплювачі, формат відповіді) налаштовуємо тут.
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
        registry.addInterceptor(requestLogInterceptor).addPathPatterns("/**");
    }

    /** Застосунок без шару View: за замовчуванням відповідаємо JSON. */
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer.defaultContentType(MediaType.APPLICATION_JSON);
    }
}
