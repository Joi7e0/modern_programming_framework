package ua.edu.catalog.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ua.edu.catalog.core.error.CommentTooOldException;
import ua.edu.catalog.core.model.Comment;
import ua.edu.catalog.core.service.CommentService;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Лаба 10 (додаткові тести): POST /comments/delete зі справжнім сервісом, AOP-аспектом і БД.
 * olena=1, maksym=4, Кобзар=1 (Flyway V2); відгук olena про Кобзаря створено 3 доби тому.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:webtest;DB_CLOSE_DELAY=-1")
@WithMockUser(username = "maksym", roles = "ADMIN")
class CommentsDeleteEndpointTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private CommentService comments;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void adminDeletesFreshComment() throws Exception {
        Comment c = comments.addComment(2, 4, "видалю через /comments/delete");

        mvc.perform(post("/comments/delete").param("bookId", "2").param("commentId", String.valueOf(c.id()))
                        .param("createdAt", c.createdAt().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deleted").value(true));

        assertTrue(comments.listComments(2).stream().noneMatch(x -> x.id() == c.id()));
    }

    @Test
    void oldCommentIsRejected() throws Exception {
        Comment old = comments.getCommentsByUser(1).stream()
                .filter(c -> c.bookId() == 1 && c.text().startsWith("Перечитую")).findFirst().orElseThrow();

        mvc.perform(post("/comments/delete").param("bookId", "1").param("commentId", String.valueOf(old.id()))
                        .param("createdAt", old.createdAt().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(CommentTooOldException.MESSAGE));
    }

    @Test
    void forgedCreatedAtIsRejected() throws Exception {
        Comment c = comments.addComment(2, 4, "дата з запиту не збігається з БД");

        mvc.perform(post("/comments/delete").param("bookId", "2").param("commentId", String.valueOf(c.id()))
                        .param("createdAt", c.createdAt().minusSeconds(60).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("createdAt не збігається з датою створення коментаря"));
        assertTrue(comments.listComments(2).stream().anyMatch(x -> x.id() == c.id()));
    }

    @Test
    void unknownBookMissingAndWrongParameters() throws Exception {
        String now = Instant.now().toString();
        mvc.perform(post("/comments/delete").param("bookId", "999").param("commentId", "1").param("createdAt", now))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Книгу з id=999 не знайдено"));
        mvc.perform(post("/comments/delete").param("bookId", "1").param("commentId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Не вказано дату створення коментаря (createdAt)"));
        mvc.perform(post("/comments/delete"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bookId і commentId мають бути додатними числами"));
        mvc.perform(post("/comments/delete").param("bookId", "1").param("commentId", "1").param("createdAt", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("createdAt must be a Instant"));
    }

    @Test
    @WithMockUser(username = "olena", roles = "USER")
    void userIsForbidden() throws Exception {
        mvc.perform(post("/comments/delete").param("bookId", "1").param("commentId", "1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAnonymousUser
    void guestIsUnauthorized() throws Exception {
        mvc.perform(post("/comments/delete").param("bookId", "1").param("commentId", "1"))
                .andExpect(status().isUnauthorized());
    }
}
