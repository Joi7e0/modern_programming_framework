package ua.edu.catalog.boot.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.edu.catalog.boot.config.CatalogProperties;
import ua.edu.catalog.boot.service.LibraryService;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GET /info — налаштування з application.yaml і статистика.
 * Приклад ін'єкції через поле: Spring заповнює поля з @Autowired і @Value після створення об'єкта.
 */
@RestController
public class InfoController {

    @Autowired
    private LibraryService library;

    @Autowired
    private CatalogProperties props;

    @Value("${spring.application.name}")
    private String appName;

    @Value("${server.port}")
    private int port;

    @GetMapping("/info")
    public Map<String, Object> info() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("application", appName);
        body.put("port", port);
        body.put("title", props.title());
        body.put("owner", props.owner());
        body.put("defaultPageSize", props.defaultPageSize());
        body.put("books", library.countBooks());
        body.put("comments", library.countComments());
        return body;
    }
}
