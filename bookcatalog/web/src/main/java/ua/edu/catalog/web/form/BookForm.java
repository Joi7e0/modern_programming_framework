package ua.edu.catalog.web.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ua.edu.catalog.core.service.CatalogService;

/**
 * Модель форми «Додати книгу». Поля зв'язуються з HTML через th:object / th:field.
 * Тексти помилок беруться з messages*.properties за кодами NotBlank.book.title тощо.
 */
public class BookForm {

    @NotBlank
    @Size(max = CatalogService.TITLE_MAX)
    private String title;

    @NotBlank
    @Size(max = CatalogService.AUTHOR_MAX)
    private String author;

    @NotNull
    @Min(CatalogService.YEAR_MIN)
    @Max(CatalogService.YEAR_MAX)
    private Integer year;

    @Size(max = CatalogService.DESCRIPTION_MAX)
    private String description;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
