package ua.edu.catalog.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Книга (таблиця books). Відгуки книги видаляються разом з нею (CascadeType.ALL + orphanRemoval). */
@Entity
@Table(name = "books")
public class BookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 120)
    private String author;

    @Column(name = "pub_year", nullable = false)
    private int year;

    @Column(length = 2000)
    private String description;

    /** Двосторонній зв'язок: власник - CommentEntity.book. LAZY: відгуки читаються лише за потреби. */
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CommentEntity> comments = new ArrayList<>();

    protected BookEntity() {
        // для Hibernate
    }

    public BookEntity(String title, String author, int year, String description) {
        this.title = title;
        this.author = author;
        this.year = year;
        this.description = description;
    }

    /** Додає відгук і заповнює обидві сторони зв'язку. */
    public void addComment(CommentEntity comment) {
        comments.add(comment);
        comment.setBook(this);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYear() {
        return year;
    }

    public String getDescription() {
        return description;
    }

    public List<CommentEntity> getComments() {
        return comments;
    }
}
