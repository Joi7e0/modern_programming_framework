package ua.edu.catalog.core.page;

import org.junit.jupiter.api.Test;
import ua.edu.catalog.core.error.ValidationException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageRequestTest {

    @Test
    void parsesSortSpecification() {
        PageRequest r = PageRequest.of(2, 5, "year,DESC");
        assertEquals("year", r.sortField());
        assertFalse(r.ascending());
        assertEquals(5, r.offset());
        assertTrue(PageRequest.of(1, 10, null).ascending());
        assertEquals("title,asc", PageRequest.of(1, 10, "").sort());
    }

    @Test
    void rejectsInvalidValues() {
        assertThrows(ValidationException.class, () -> PageRequest.of(0, 10, "title"));
        assertThrows(ValidationException.class, () -> PageRequest.of(1, 0, "title"));
        assertThrows(ValidationException.class, () -> PageRequest.of(1, 51, "title"));
        assertThrows(ValidationException.class, () -> PageRequest.of(1, 10, "price"));
        assertThrows(ValidationException.class, () -> PageRequest.of(1, 10, "title,up"));
    }

    @Test
    void computesTotalPages() {
        Page<String> page = Page.of(List.of("a", "b"), PageRequest.of(1, 10, "title"), 15);
        assertEquals(2, page.totalPages());
        assertEquals(0, Page.of(List.of(), PageRequest.of(1, 10, "title"), 0).totalPages());
    }
}
