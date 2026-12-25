package ua.edu.catalog.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import ua.edu.catalog.web.config.WebConfig;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Перевірка JSON API (/api/...): DispatcherServlet і @EnableWebMvc, маршрути, JSON,
 * CRUD відгуків через сервіси core і JPA-адаптери persistence (H2 у пам'яті, схема - Flyway).
 * Лаба 9: запити від імені ADMIN (maksym) через фільтри Spring Security.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:webtest;DB_CLOSE_DELAY=-1")
@WithMockUser(username = "maksym", roles = "ADMIN")
class SpringMvcTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void dispatcherServletAndMvcConfigAreRegistered() {
        assertNotNull(context.getBean(DispatcherServlet.class));
        assertTrue(WebConfig.class.isAnnotationPresent(EnableWebMvc.class));
    }

    @Test
    void booksReturnsJsonList() throws Exception {
        mvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.size").value(5));
    }

    @Test
    void bookDetailsContainComments() throws Exception {
        mvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.book.id").value(1))
                .andExpect(jsonPath("$.comments").isArray());
    }

    @Test
    void commentCrudThroughCoreAndPersistence() throws Exception {
        MvcResult created = mvc.perform(post("/api/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\": 2, \"text\": \"Spring MVC\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.bookId").value(2))
                .andExpect(jsonPath("$.author").value("maksym"))
                .andExpect(jsonPath("$.bookTitle").value("Лісова пісня"))
                .andReturn();
        Matcher m = Pattern.compile("\"id\":(\\d+)").matcher(created.getResponse().getContentAsString());
        assertTrue(m.find());
        String id = m.group(1);

        mvc.perform(get("/api/books/2/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")].text").value("Spring MVC"));

        mvc.perform(delete("/api/books/2/comments/" + id)).andExpect(status().isNoContent());
    }

    @Test
    void errorsHaveStatusAndJsonBody() throws Exception {
        // лаба 10: єдиний формат {"error": "текст", "status": ..., "path": ...}
        mvc.perform(get("/api/books/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Книгу з id=999 не знайдено"))
                .andExpect(jsonPath("$.path").value("/api/books/999"));
        mvc.perform(get("/api/books/abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/books/0")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/comments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\": 1, \"text\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("text is required"));
        mvc.perform(post("/api/comments").contentType(MediaType.APPLICATION_JSON).content("{\"text\": \"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bookId is required"));
        mvc.perform(post("/api/comments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\": 999, \"text\": \"x\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/no-such-page")).andExpect(status().isNotFound());
    }
}
