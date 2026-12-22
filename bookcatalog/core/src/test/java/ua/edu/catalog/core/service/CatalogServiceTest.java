package ua.edu.catalog.core.service;

import org.junit.jupiter.api.Test;
import ua.edu.catalog.core.error.NotFoundException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.Book;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CatalogServiceTest {

    private final CatalogService service = new CatalogService(new InMemoryPorts.Catalog()
            .with(new Book(1, "Кобзар", "Тарас Шевченко", 1840, "")));

    @Test
    void returnsExistingBook() {
        assertEquals("Кобзар", service.getBook(1).title());
    }

    @Test
    void unknownBookIsNotFound() {
        assertThrows(NotFoundException.class, () -> service.getBook(99));
        assertThrows(ValidationException.class, () -> service.getBook(0));
    }

    @Test
    void normalizesQuery() {
        assertNull(CatalogService.normalizeQuery("   "));
        assertEquals("коб", CatalogService.normalizeQuery("  коб "));
        assertThrows(ValidationException.class, () -> CatalogService.normalizeQuery("x".repeat(101)));
    }

    @Test
    void addsBookWithTrimmedFields() {
        Book b = service.addBook("  Енеїда ", " Іван Котляревський ", 1798, "   ");
        assertEquals(2, b.id());
        assertEquals("Енеїда", b.title());
        assertEquals("Іван Котляревський", b.author());
        assertNull(b.description());
        assertEquals("Енеїда", service.getBook(2).title());
    }

    @Test
    void rejectsInvalidBook() {
        assertThrows(ValidationException.class, () -> service.addBook(" ", "A", 2000, null));
        assertThrows(ValidationException.class, () -> service.addBook("T", "", 2000, null));
        assertThrows(ValidationException.class, () -> service.addBook("T", "A", 0, null));
        assertThrows(ValidationException.class, () -> service.addBook("t".repeat(201), "A", 2000, null));
    }

    @Test
    void deletesBook() {
        Book removed = service.deleteBook(1);
        assertEquals("Кобзар", removed.title());
        assertThrows(NotFoundException.class, () -> service.getBook(1));
        assertThrows(NotFoundException.class, () -> service.deleteBook(1));
    }
}
