package ua.edu.catalog.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.service.CatalogService;
import ua.edu.catalog.core.service.CommentService;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Лаба 8: сторінки на JPA - книга з відгуками, форма відгуку, коментарі користувача, каскадне видалення.
 * Тестові дані (15 книг, 4 користувачі, 8 відгуків) створює міграція Flyway V2__test_data.sql:
 * id користувачів - olena=1, andriy=2, iryna=3, maksym=4; id книг - за порядком вставки (Кобзар=1).
 * Лаба 9: за замовчуванням запити від ADMIN maksym (@WithMockUser), відгук через форму - від USER iryna.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:webtest;DB_CLOSE_DELAY=-1")
@WithMockUser(username = "maksym", roles = "ADMIN")
class JpaPagesTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private CatalogService catalog;
    @Autowired
    private CommentService comments;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void coreServicesRunInTransactions() {
        // jakarta.transaction.Transactional у core -> Spring обгортає сервіси транзакційним проксі
        assertTrue(AopUtils.isAopProxy(catalog));
        assertTrue(AopUtils.isAopProxy(comments));
    }

    @Test
    void bookPageShowsCommentsAndForm() throws Exception {
        mvc.perform(get("/books/1").header("Accept-Language", "uk"))
                .andExpect(status().isOk())
                .andExpect(view().name("book"))
                .andExpect(content().string(containsString("<h1>Кобзар</h1>")))
                .andExpect(content().string(containsString("Перечитую щороку")))
                .andExpect(content().string(containsString("href=\"/users/2/comments\"")))
                .andExpect(content().string(containsString("Ви пишете як: maksym")));
    }

    @Test
    @WithMockUser(username = "iryna", roles = "USER")
    void commentFormAddsCommentOfCurrentUser() throws Exception {
        mvc.perform(post("/books/2/comments").with(csrf()).param("text", "Відгук через форму"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/2"))
                .andExpect(flash().attribute("commentAdded", "iryna"));

        mvc.perform(get("/users/3/comments").header("Accept-Language", "uk"))
                .andExpect(content().string(containsString("Відгук через форму")))
                .andExpect(content().string(containsString("Лісова пісня (#2)")));
    }

    @Test
    void invalidCommentFormShowsErrors() throws Exception {
        mvc.perform(post("/books/2/comments").with(csrf()).header("Accept-Language", "uk")
                        .param("text", " "))
                .andExpect(status().isOk())
                .andExpect(view().name("book"))
                .andExpect(model().attributeHasFieldErrors("commentForm", "text"))
                .andExpect(content().string(containsString("Напишіть текст відгуку")));
    }

    @Test
    void userCommentsPageShowsCommentsWithBooks() throws Exception {
        mvc.perform(get("/users/1/comments").header("Accept-Language", "uk"))
                .andExpect(status().isOk())
                .andExpect(view().name("user-comments"))
                .andExpect(model().attribute("username", "olena"))
                .andExpect(model().attribute("comments", hasSize(3)))
                .andExpect(content().string(containsString("Коментарі користувача: olena")))
                .andExpect(content().string(containsString("href=\"/books/11\"")))
                .andExpect(content().string(not(containsString("Тримаю на столі"))));
    }

    @Test
    void usersPageAndUnknownUser() throws Exception {
        mvc.perform(get("/users").header("Accept-Language", "en"))
                .andExpect(status().isOk())
                .andExpect(view().name("users"))
                .andExpect(content().string(containsString("maksym")))
                .andExpect(content().string(containsString("ADMIN")));
        mvc.perform(get("/users/99/comments"))
                .andExpect(redirectedUrl("/problem"))
                .andExpect(flash().attribute("status", 404));
    }

    @Test
    void deletingBookDeletesItsCommentsByCascade() throws Exception {
        Book book = catalog.addBook("Каскад", "Тест", 2026, null);
        comments.addComment(book.id(), 4, "буде видалено разом з книгою");

        mvc.perform(post("/books/" + book.id() + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"))
                .andExpect(flash().attribute("deletedTitle", "Каскад"));

        assertTrue(comments.getCommentsByUser(4).stream().noneMatch(c -> c.bookId() == book.id()));
        mvc.perform(get("/books/" + book.id()))
                .andExpect(redirectedUrl("/problem"))
                .andExpect(flash().attribute("message", "Книгу з id=" + book.id() + " не знайдено"));
    }
}
