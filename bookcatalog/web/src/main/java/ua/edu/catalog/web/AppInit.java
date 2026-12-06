package ua.edu.catalog.web;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.edu.catalog.core.port.RepositoryProvider;
import ua.edu.catalog.core.service.CatalogService;
import ua.edu.catalog.core.service.CommentService;

import java.time.Clock;
import java.util.ServiceLoader;

/**
 * Composition root: під час старту знаходить реалізацію портів через ServiceLoader
 * (модуль persistence підключений лише як runtime-залежність), створює сервіси core
 * і кладе їх у ServletContext.
 */
@WebListener
public class AppInit implements ServletContextListener {

    public static final String CATALOG_SERVICE = "catalogService";
    public static final String COMMENT_SERVICE = "commentService";

    private static final Logger log = LoggerFactory.getLogger(AppInit.class);

    private RepositoryProvider provider;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        provider = ServiceLoader.load(RepositoryProvider.class, AppInit.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No RepositoryProvider implementation on classpath"));

        CatalogService catalog = new CatalogService(provider.catalogRepository());
        CommentService comments = new CommentService(provider.commentRepository(), catalog, Clock.systemUTC());

        ServletContext ctx = sce.getServletContext();
        ctx.setAttribute(CATALOG_SERVICE, catalog);
        ctx.setAttribute(COMMENT_SERVICE, comments);
        log.info("Application started with repository provider {}", provider.getClass().getSimpleName());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (provider != null) {
            provider.close();
            log.info("Repository provider closed");
        }
    }
}
