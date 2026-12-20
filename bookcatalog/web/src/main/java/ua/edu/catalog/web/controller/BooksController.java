package ua.edu.catalog.web.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Book;
import ua.edu.catalog.core.page.PageRequest;
import ua.edu.catalog.core.service.CatalogService;
import ua.edu.catalog.web.form.BookForm;
import ua.edu.catalog.web.mail.MailService;

/**
 * Сторінки каталогу (Thymeleaf). Методи повертають ім'я шаблону, а дані передають через Model.
 */
@Controller
@RequestMapping("/books")
public class BooksController {

    private static final Logger log = LoggerFactory.getLogger(BooksController.class);
    private static final String DEFAULT_SORT = "title";

    private final CatalogService catalog;
    private final MailService mailService;
    private final int pageSize;

    public BooksController(CatalogService catalog, MailService mailService,
                           @Value("${catalog.default-page-size:10}") int pageSize) {
        this.catalog = catalog;
        this.mailService = mailService;
        this.pageSize = pageSize;
    }

    /** GET /books -> templates/books.html */
    @GetMapping
    public String list(@RequestParam(name = "q", required = false) String q,
                       @RequestParam(name = "page", defaultValue = "1") int page,
                       @RequestParam(name = "sort", defaultValue = DEFAULT_SORT) String sort,
                       Model model) {
        model.addAttribute("page", catalog.search(q, PageRequest.of(page, pageSize, sort)));
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        return "books";
    }

    /** GET /books/add -> порожня форма templates/book-form.html */
    @GetMapping("/add")
    public String form(Model model) {
        model.addAttribute("book", new BookForm());
        return "book-form";
    }

    /** POST /books/add: перевірка полів, збереження через core, лист про нову книгу, redirect на список. */
    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("book") BookForm form, BindingResult result,
                      RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "book-form";
        }
        try {
            Book b = catalog.addBook(form.getTitle(), form.getAuthor(), form.getYear(), form.getDescription());
            log.info("Book created id={} title='{}'", b.id(), b.title());
            redirect.addFlashAttribute("addedTitle", b.title());
            redirect.addFlashAttribute("mailStatus", sendMail(b));
        } catch (ValidationException e) {
            result.reject("book.invalid", e.getMessage());
            return "book-form";
        }
        return "redirect:/books?sort=id,desc";
    }

    /** Лист не повинен ламати додавання книги: помилку SMTP лише логуємо і показуємо попередження. */
    private String sendMail(Book b) {
        try {
            return mailService.sendNewBookEmail(b) ? "sent" : "disabled";
        } catch (RuntimeException e) {
            log.warn("E-mail for book id={} not sent: {}", b.id(), rootMessage(e));
            return "failed";
        }
    }

    private static String rootMessage(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t.getClass().getSimpleName() + ": " + t.getMessage();
    }
}
