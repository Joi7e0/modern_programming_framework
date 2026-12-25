package ua.edu.catalog.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Сторінки Thymeleaf: список (th:each, th:if), форма (form binding), локалізація за Accept-Language. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:webtest;DB_CLOSE_DELAY=-1")
@WithMockUser(username = "maksym", roles = "ADMIN")
class ThymeleafPagesTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void booksPageRendersListInUkrainian() throws Exception {
        mvc.perform(get("/books").header("Accept-Language", "uk"))
                .andExpect(status().isOk())
                .andExpect(view().name("books"))
                .andExpect(model().attributeExists("page"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("<h1>Книги</h1>")))
                .andExpect(content().string(containsString("Додати книгу")))
                .andExpect(content().string(containsString("<table class=\"books\">")));
    }

    @Test
    void emptyResultShowsMessage() throws Exception {
        mvc.perform(get("/books").param("q", "немає-такої-книги").header("Accept-Language", "uk"))
                .andExpect(content().string(containsString("Немає книг")))
                .andExpect(content().string(not(containsString("<table"))));
        mvc.perform(get("/books").param("q", "no-such-book").header("Accept-Language", "en"))
                .andExpect(content().string(containsString("No books")));
    }

    @Test
    void englishLocaleFromAcceptLanguage() throws Exception {
        mvc.perform(get("/books").header("Accept-Language", "en-US,en;q=0.9"))
                .andExpect(content().string(containsString("<h1>Books</h1>")))
                .andExpect(content().string(containsString("Add book")));
    }

    @Test
    void formBindingAddsBook() throws Exception {
        mvc.perform(get("/books/add").header("Accept-Language", "uk"))
                .andExpect(status().isOk())
                .andExpect(view().name("book-form"))
                .andExpect(content().string(containsString("name=\"title\"")));

        mvc.perform(post("/books/add").with(csrf())
                        .param("title", "Енеїда")
                        .param("author", "Іван Котляревський")
                        .param("year", "1798")
                        .param("description", "Бурлескна поема"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books?sort=id,desc"))
                .andExpect(flash().attribute("addedTitle", "Енеїда"));

        mvc.perform(get("/books").param("q", "Енеїда").header("Accept-Language", "uk"))
                .andExpect(content().string(containsString("Енеїда")));
    }

    @Test
    void invalidFormShowsLocalizedErrors() throws Exception {
        mvc.perform(post("/books/add").with(csrf()).header("Accept-Language", "uk")
                        .param("title", "").param("author", "").param("year", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("book-form"))
                .andExpect(model().attributeHasFieldErrors("book", "title", "author", "year"))
                .andExpect(content().string(containsString("Вкажіть назву")))
                .andExpect(content().string(containsString("Рік має бути числом")));
    }

    /** Лаба 10: помилка сторінки -> редирект на /problem з flash-атрибутами. */
    @Test
    void wrongPageParameterRedirectsToProblemPage() throws Exception {
        mvc.perform(get("/books").param("page", "abc").header("Accept-Language", "uk"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/problem"))
                .andExpect(flash().attribute("status", 400))
                .andExpect(flash().attribute("message", "Неправильне значення параметра page: abc"));
    }

    @Test
    void problemPageShowsMessageWithOriginalStatus() throws Exception {
        mvc.perform(get("/problem").flashAttr("status", 404).flashAttr("error", "Not Found")
                        .flashAttr("message", "Книгу з id=999 не знайдено").header("Accept-Language", "uk"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(content().string(containsString("Книгу з id=999 не знайдено")));
        // без помилки сторінка не потрібна
        mvc.perform(get("/problem")).andExpect(redirectedUrl("/books"));
    }
}
