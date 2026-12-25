package ua.edu.catalog.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ua.edu.catalog.core.service.CommentService;

/**
 * Модель форми «Додати відгук» на сторінці книги. Лаба 9: автор - поточний користувач (principal),
 * тому у формі лише текст. Тексти помилок - з messages*.properties (NotBlank.commentForm.text тощо).
 */
public class CommentForm {

    @NotBlank
    @Size(max = CommentService.TEXT_MAX)
    private String text;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
