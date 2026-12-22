package ua.edu.catalog.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ua.edu.catalog.core.service.CommentService;

/**
 * Модель форми «Додати відгук» на сторінці книги (лаба 8): користувач зі списку і текст.
 * Тексти помилок - з messages*.properties за кодами NotNull.commentForm.userId тощо.
 */
public class CommentForm {

    @NotNull
    private Long userId;

    @NotBlank
    @Size(max = CommentService.TEXT_MAX)
    private String text;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
