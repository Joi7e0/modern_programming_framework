package ua.edu.catalog.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ua.edu.catalog.persistence.entity.BookEntity;

/** Spring Data: CRUD для книг. SQL генерує Hibernate з назви методу. */
public interface BookRepository extends JpaRepository<BookEntity, Long> {

    /** Пошук без урахування регістру за назвою або автором (LIKE %...%), з пагінацією і сортуванням. */
    Page<BookEntity> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
            String title, String author, Pageable pageable);
}
