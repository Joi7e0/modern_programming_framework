package ua.edu.catalog.boot.startup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import ua.edu.catalog.boot.service.LibraryService;

import java.util.Arrays;
import java.util.Set;

/**
 * Після старту застосунку виводить у лог біни проєкту і кілька автоконфігурованих бінів,
 * а потім звертається до БД через ланцюжок бінів — так видно, що все завантажилось і зв'язалось.
 * Залежності ін'єктуються через поля.
 */
@Component
public class StartupReport implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupReport.class);
    /** Класи бінів, які створює автоконфігурація Spring Boot (не ми). */
    private static final Set<String> AUTO_CONFIGURED = Set.of(
            "com.zaxxer.hikari.HikariDataSource",
            "org.springframework.jdbc.core.JdbcTemplate",
            "tools.jackson.databind.json.JsonMapper",
            "org.springframework.web.servlet.DispatcherServlet");

    @Autowired
    private ApplicationContext context;

    @Autowired
    private LibraryService library;

    @Override
    public void run(ApplicationArguments args) {
        String[] names = context.getBeanDefinitionNames();
        log.info("Spring context: {} beans in total", names.length);
        Arrays.stream(names).sorted().forEach(name -> {
            Class<?> type = context.getType(name);
            if (type == null) {
                return;
            }
            if (type.getName().startsWith("ua.edu.catalog")) {
                log.info("  project bean   {} -> {}", name, type.getName());
            } else if (AUTO_CONFIGURED.contains(type.getName())) {
                log.info("  auto-configured {} -> {}", name, type.getName());
            }
        });
        log.info("Check: {} books, {} comments in the database",
                library.countBooks(), library.countComments());
    }
}
