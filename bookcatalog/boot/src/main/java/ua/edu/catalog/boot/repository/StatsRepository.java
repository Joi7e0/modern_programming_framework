package ua.edu.catalog.boot.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Статистика каталогу. JdbcTemplate (і DataSource під ним) Spring Boot створює сам
 * за налаштуваннями spring.datasource.* — це автоконфігурація.
 */
@Repository
public class StatsRepository {

    private final JdbcTemplate jdbc;

    /** Ін'єкція через конструктор (@Autowired не потрібен, якщо конструктор один). */
    public StatsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long countBooks() {
        return count("SELECT COUNT(*) FROM books");
    }

    public long countComments() {
        return count("SELECT COUNT(*) FROM comments");
    }

    private long count(String sql) {
        Long n = jdbc.queryForObject(sql, Long.class);
        return n == null ? 0 : n;
    }
}
