package ua.edu.catalog.web.startup;

import jakarta.servlet.ServletContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Comparator;

/**
 * Після старту показує в лозі, що DispatcherServlet зареєстровано автоматично,
 * і таблицю маршрутів: шаблон URL -> метод контролера.
 */
@Component
public class StartupReport implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupReport.class);

    private final ServletContext servletContext;
    private final DispatcherServlet dispatcherServlet;
    private final RequestMappingHandlerMapping handlerMapping;

    public StartupReport(ServletContext servletContext, DispatcherServlet dispatcherServlet,
                         RequestMappingHandlerMapping requestMappingHandlerMapping) {
        this.servletContext = servletContext;
        this.dispatcherServlet = dispatcherServlet;
        this.handlerMapping = requestMappingHandlerMapping;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("DispatcherServlet bean: {}", dispatcherServlet.getClass().getName());
        servletContext.getServletRegistrations().forEach((name, reg) ->
                log.info("Servlet '{}' ({}) mapped to {}", name, reg.getClassName(), reg.getMappings()));

        log.info("Routes ({}):", handlerMapping.getHandlerMethods().size());
        handlerMapping.getHandlerMethods().entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getKey().toString()))
                .forEach(e -> log.info("  {} -> {}.{}()", e.getKey(),
                        e.getValue().getBeanType().getSimpleName(), e.getValue().getMethod().getName()));
    }
}
