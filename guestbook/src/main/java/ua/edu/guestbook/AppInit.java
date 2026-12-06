package ua.edu.guestbook;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.h2.jdbcx.JdbcConnectionPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Слухач життєвого циклу веб-додатку.
 * Jetty викликає contextInitialized() один раз під час старту (до першого запиту),
 * а contextDestroyed() — під час зупинки.
 *
 * Тут ми: створюємо пул з'єднань до H2, виконуємо DDL (CREATE TABLE IF NOT EXISTS)
 * і кладемо DAO у ServletContext, щоб сервлети могли його отримати.
 */
@WebListener
public class AppInit implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(AppInit.class);

    public static final String DB_URL = "jdbc:h2:file:./data/guest;AUTO_SERVER=TRUE";
    public static final String DAO_ATTR = "commentDao";

    private static final String DDL = """
            CREATE TABLE IF NOT EXISTS comments (
                id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                author     VARCHAR(64)   NOT NULL,
                text       VARCHAR(1000) NOT NULL,
                created_at TIMESTAMP     DEFAULT CURRENT_TIMESTAMP NOT NULL
            )
            """;

    private JdbcConnectionPool pool;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            Files.createDirectories(Path.of("data"));
            pool = JdbcConnectionPool.create(DB_URL, "sa", "");
            try (Connection c = pool.getConnection(); Statement st = c.createStatement()) {
                st.execute(DDL);
            }
            sce.getServletContext().setAttribute(DAO_ATTR, new CommentDao(pool));
            log.info("Database initialized: {} (file: {})",
                    DB_URL, Path.of("data", "guest.mv.db").toAbsolutePath());
        } catch (Exception e) {
            log.error("Database initialization failed", e);
            throw new IllegalStateException("Cannot initialize database", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (pool != null) {
            pool.dispose();
            log.info("Connection pool closed");
        }
    }
}
