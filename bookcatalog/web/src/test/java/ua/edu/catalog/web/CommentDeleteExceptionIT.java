package ua.edu.catalog.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.edu.catalog.core.error.BookNotFoundException;
import ua.edu.catalog.core.error.CommentTooOldException;
import ua.edu.catalog.core.error.InvalidCommentDeleteException;
import ua.edu.catalog.core.service.CommentService;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Лаба 10: інтеграційний тест обробки винятків. CommentService замінено моком (@MockitoBean),
 * тож перевіряємо лише шлях "виняток -> GlobalApiExceptionHandler -> HTTP-статус + JSON".
 * Окрема БД webit, бо контекст із моком - інший, ніж у решти тестів.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:webit;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@WithMockUser(username = "maksym", roles = "ADMIN")
class CommentDeleteExceptionIT {

    private static final Instant CREATED = Instant.parse("2024-01-01T10:00:00Z");

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CommentService commentService;

    @Test
    void tooOldCommentReturns400WithMessage() throws Exception {
        doThrow(new CommentTooOldException()).when(commentService).delete(1L, 2L, CREATED);

        mvc.perform(post("/comments/delete")
                        .param("bookId", "1")
                        .param("commentId", "2")
                        .param("createdAt", CREATED.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Коментар створено більше ніж 24 години тому і не може бути видалений"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/comments/delete"));
    }

    // --- додаткові тести ---

    @Test
    void invalidDeleteReturns400() throws Exception {
        doThrow(new InvalidCommentDeleteException("bookId і commentId мають бути додатними числами"))
                .when(commentService).delete(anyLong(), anyLong(), any());

        mvc.perform(post("/comments/delete").param("bookId", "0").param("commentId", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bookId і commentId мають бути додатними числами"));
    }

    @Test
    void unknownBookReturns404() throws Exception {
        doThrow(new BookNotFoundException(999)).when(commentService).delete(999L, 2L, CREATED);

        mvc.perform(post("/comments/delete")
                        .param("bookId", "999").param("commentId", "2").param("createdAt", CREATED.toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Книгу з id=999 не знайдено"));
    }

    @Test
    void validRequestReturns200AndCallsService() throws Exception {
        mvc.perform(post("/comments/delete")
                        .param("bookId", "1").param("commentId", "2").param("createdAt", CREATED.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deleted").value(true));

        verify(commentService).delete(1L, 2L, CREATED);
    }
}
