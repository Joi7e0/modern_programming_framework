package ua.edu.catalog.boot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ua.edu.catalog.boot.config.CatalogProperties;
import ua.edu.catalog.boot.repository.StatsRepository;
import ua.edu.catalog.boot.service.LibraryService;
import ua.edu.catalog.boot.web.BookController;
import ua.edu.catalog.boot.web.InfoController;
import ua.edu.catalog.boot.web.RequestLogFilter;
import ua.edu.catalog.core.port.RepositoryProvider;
import ua.edu.catalog.core.service.CatalogService;
import ua.edu.catalog.core.service.CommentService;

import java.time.Clock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Перевірка завантаження бінів, їхньої взаємодії і налаштувань.
 * Тест піднімає увесь контекст Spring, але з БД у пам'яті і своїм розміром сторінки.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:boottest;DB_CLOSE_DELAY=-1",
        "catalog.default-page-size=3"
})
class BookCatalogApplicationTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private WebApplicationContext webContext;

    @Autowired
    private LibraryService library;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webContext).build();
    }

    @Test
    void allBeansAreLoaded() {
        // @Component / @Service / @Repository / @RestController
        assertNotNull(context.getBean(BookController.class));
        assertNotNull(context.getBean(InfoController.class));
        assertNotNull(context.getBean(RequestLogFilter.class));
        assertNotNull(context.getBean(LibraryService.class));
        assertNotNull(context.getBean(StatsRepository.class));
        // @Bean з CoreConfig
        assertNotNull(context.getBean(RepositoryProvider.class));
        assertNotNull(context.getBean(CatalogService.class));
        assertNotNull(context.getBean(CommentService.class));
        assertNotNull(context.getBean(Clock.class));
        // автоконфігурація Spring Boot
        assertNotNull(context.getBean(JdbcTemplate.class));
    }

    @Test
    void beansAreSingletons() {
        assertSame(context.getBean(CatalogService.class), context.getBean(CatalogService.class));
        assertSame(library, context.getBean(LibraryService.class));
    }

    @Test
    void propertiesAreBound() {
        CatalogProperties props = context.getBean(CatalogProperties.class);
        assertEquals(3, props.defaultPageSize());
        assertEquals("bookcatalog-boot", context.getEnvironment().getProperty("spring.application.name"));
    }

    @Test
    void beansWorkTogether() {
        // LibraryService -> CatalogService -> JDBC-репозиторій -> H2; розмір сторінки з налаштувань
        assertEquals(3, library.search(null, null, null, null).items().size());
        assertTrue(library.countBooks() > 0);
    }

    @Test
    void restEndpointsWork() throws Exception {
        mvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(3));
        mvc.perform(get("/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.application").value("bookcatalog-boot"));
        mvc.perform(post("/books/2/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Test\",\"text\":\"Spring Boot\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));
        mvc.perform(get("/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        mvc.perform(get("/books/abc"))
                .andExpect(status().isBadRequest());
    }
}
