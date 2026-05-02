package com.library.repository;

import com.library.dto.BookAuthorDTO;
import com.library.entity.Author;
import com.library.entity.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for AuthorRepository and BookRepository.
 * Uses @DataJpaTest which spins up an in-memory H2 database.
 */
@DataJpaTest
class RepositoryTest {

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private BookRepository bookRepository;

    private Author savedAuthor1;
    private Author savedAuthor2;
    private Book savedBook1;
    private Book savedBook2;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
        authorRepository.deleteAll();

        savedAuthor1 = authorRepository.save(
                new Author("George Orwell", "British", 1903, "Known for dystopian fiction."));
        savedAuthor2 = authorRepository.save(
                new Author("J.K. Rowling", "British", 1965, "Author of Harry Potter."));

        savedBook1 = bookRepository.save(
                new Book("1984", "978-0451524935", 1949, "Dystopian", 9.99, savedAuthor1));
        savedBook2 = bookRepository.save(
                new Book("Animal Farm", "978-0451526342", 1945, "Satire", 7.99, savedAuthor1));
        bookRepository.save(
                new Book("Harry Potter and the Sorcerer's Stone", "978-0439708180", 1997, "Fantasy", 12.99, savedAuthor2));
    }

    // ===== AuthorRepository Tests =====

    @Test
    @DisplayName("Should save and retrieve author by ID")
    void testSaveAndFindAuthorById() {
        Optional<Author> found = authorRepository.findById(savedAuthor1.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("George Orwell");
        assertThat(found.get().getNationality()).isEqualTo("British");
    }

    @Test
    @DisplayName("Should find all authors")
    void testFindAllAuthors() {
        List<Author> authors = authorRepository.findAll();
        assertThat(authors).hasSize(2);
    }

    @Test
    @DisplayName("Should find authors by nationality (case-insensitive)")
    void testFindByNationalityIgnoreCase() {
        List<Author> britishAuthors = authorRepository.findByNationalityIgnoreCase("british");
        assertThat(britishAuthors).hasSize(2);
    }

    @Test
    @DisplayName("Should find author by name (case-insensitive)")
    void testFindByNameIgnoreCase() {
        Optional<Author> found = authorRepository.findByNameIgnoreCase("george orwell");
        assertThat(found).isPresent();
        assertThat(found.get().getBirthYear()).isEqualTo(1903);
    }

    @Test
    @DisplayName("Should find authors who have books using custom JPQL JOIN query")
    void testFindAuthorsWithBooks() {
        List<Author> authorsWithBooks = authorRepository.findAuthorsWithBooks();
        assertThat(authorsWithBooks).hasSize(2);
    }

    @Test
    @DisplayName("Should search authors by name keyword")
    void testSearchByName() {
        List<Author> results = authorRepository.searchByName("orwell");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("George Orwell");
    }

    @Test
    @DisplayName("Should update an author successfully")
    void testUpdateAuthor() {
        savedAuthor1.setBio("Updated biography");
        Author updated = authorRepository.save(savedAuthor1);
        assertThat(updated.getBio()).isEqualTo("Updated biography");
    }

    @Test
    @DisplayName("Should delete an author")
    void testDeleteAuthor() {
        authorRepository.delete(savedAuthor2);
        Optional<Author> found = authorRepository.findById(savedAuthor2.getId());
        assertThat(found).isNotPresent();
    }

    // ===== BookRepository Tests =====

    @Test
    @DisplayName("Should save and retrieve book by ID")
    void testSaveAndFindBookById() {
        Optional<Book> found = bookRepository.findById(savedBook1.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("1984");
        assertThat(found.get().getIsbn()).isEqualTo("978-0451524935");
    }

    @Test
    @DisplayName("Should find all books")
    void testFindAllBooks() {
        List<Book> books = bookRepository.findAll();
        assertThat(books).hasSize(3);
    }

    @Test
    @DisplayName("Should find book by ISBN")
    void testFindByIsbn() {
        Optional<Book> found = bookRepository.findByIsbn("978-0451524935");
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("1984");
    }

    @Test
    @DisplayName("Should return empty when ISBN not found")
    void testFindByIsbnNotFound() {
        Optional<Book> found = bookRepository.findByIsbn("000-0000000000");
        assertThat(found).isNotPresent();
    }

    @Test
    @DisplayName("Should find books by author ID")
    void testFindByAuthorId() {
        List<Book> orwellBooks = bookRepository.findByAuthorId(savedAuthor1.getId());
        assertThat(orwellBooks).hasSize(2);
    }

    @Test
    @DisplayName("Should find books by genre (case-insensitive)")
    void testFindByGenreIgnoreCase() {
        List<Book> dystopian = bookRepository.findByGenreIgnoreCase("dystopian");
        assertThat(dystopian).hasSize(1);
        assertThat(dystopian.get(0).getTitle()).isEqualTo("1984");
    }

    @Test
    @DisplayName("Should execute inner join query and return BookAuthorDTO list")
    void testFindAllBooksWithAuthors() {
        List<BookAuthorDTO> result = bookRepository.findAllBooksWithAuthors();
        assertThat(result).hasSize(3);
        // All DTOs should have both book and author data
        result.forEach(dto -> {
            assertThat(dto.getBookTitle()).isNotNull();
            assertThat(dto.getAuthorName()).isNotNull();
            assertThat(dto.getAuthorNationality()).isNotNull();
        });
    }

    @Test
    @DisplayName("Should find books by author name using inner join query")
    void testFindBooksByAuthorName() {
        List<BookAuthorDTO> result = bookRepository.findBooksByAuthorName("Orwell");
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getAuthorName()).isEqualTo("George Orwell");
    }

    @Test
    @DisplayName("Should detect duplicate ISBN excluding a given ID")
    void testExistsByIsbnAndIdNot() {
        boolean exists = bookRepository.existsByIsbnAndIdNot("978-0451524935", savedBook2.getId());
        assertThat(exists).isTrue();

        boolean selfCheck = bookRepository.existsByIsbnAndIdNot("978-0451524935", savedBook1.getId());
        assertThat(selfCheck).isFalse(); // should not flag own ISBN
    }

    @Test
    @DisplayName("Should update a book successfully")
    void testUpdateBook() {
        savedBook1.setTitle("Nineteen Eighty-Four");
        savedBook1.setPrice(14.99);
        Book updated = bookRepository.save(savedBook1);
        assertThat(updated.getTitle()).isEqualTo("Nineteen Eighty-Four");
        assertThat(updated.getPrice()).isEqualTo(14.99);
    }

    @Test
    @DisplayName("Should delete a book")
    void testDeleteBook() {
        bookRepository.delete(savedBook1);
        Optional<Book> found = bookRepository.findById(savedBook1.getId());
        assertThat(found).isNotPresent();
    }
}
