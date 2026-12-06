package ua.edu.catalog.core.page;

import ua.edu.catalog.core.error.ValidationException;

import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/**
 * Параметри запиту сторінки: номер (з 1), розмір і сортування.
 * Усі перевірки виконуються тут, тому некоректний PageRequest створити неможливо.
 */
public record PageRequest(int page, int size, String sortField, boolean ascending) {

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_SIZE = 50;
    public static final String DEFAULT_SORT = "title,asc";
    public static final Set<String> SORT_FIELDS = Set.of("id", "title", "author", "year");

    public PageRequest {
        if (page < 1) {
            throw new ValidationException("page must be >= 1");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new ValidationException("size must be between 1 and " + MAX_SIZE);
        }
        if (sortField == null || !SORT_FIELDS.contains(sortField)) {
            throw new ValidationException("sort field must be one of " + new TreeSet<>(SORT_FIELDS));
        }
    }

    /** Розбирає sort у форматі "field" або "field,asc|desc". */
    public static PageRequest of(int page, int size, String sort) {
        String spec = (sort == null || sort.isBlank()) ? DEFAULT_SORT : sort.strip().toLowerCase(Locale.ROOT);
        String[] parts = spec.split(",", -1);
        if (parts.length > 2) {
            throw new ValidationException("sort must look like 'field' or 'field,asc|desc'");
        }
        boolean ascending = true;
        if (parts.length == 2) {
            String direction = parts[1].strip();
            if (direction.equals("desc")) {
                ascending = false;
            } else if (!direction.equals("asc")) {
                throw new ValidationException("sort direction must be 'asc' or 'desc'");
            }
        }
        return new PageRequest(page, size, parts[0].strip(), ascending);
    }

    public long offset() {
        return (long) (page - 1) * size;
    }

    public String sort() {
        return sortField + (ascending ? ",asc" : ",desc");
    }
}
