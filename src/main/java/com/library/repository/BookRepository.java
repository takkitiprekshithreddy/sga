package com.library.repository;

import com.library.dto.BookAuthorDTO;
import com.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Book entity.
 * Extends JpaRepository to inherit standard CRUD operations.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Find books by author ID.
     */
    List<Book> findByAuthorId(Long authorId);

    /**
     * Find a book by ISBN.
     */
    Optional<Book> findByIsbn(String isbn);

    /**
     * Find books by genre (case-insensitive).
     */
    List<Book> findByGenreIgnoreCase(String genre);

    /**
     * Custom JPQL INNER JOIN query between Book and Author.
     * Returns a list of BookAuthorDTO objects combining data from both entities.
     */
    @Query("SELECT new com.library.dto.BookAuthorDTO(" +
           "b.id, b.title, b.isbn, b.publicationYear, b.genre, b.price, " +
           "a.id, a.name, a.nationality) " +
           "FROM Book b INNER JOIN b.author a " +
           "ORDER BY a.name ASC, b.title ASC")
    List<BookAuthorDTO> findAllBooksWithAuthors();

    /**
     * Custom JPQL query: find books by author name keyword (inner join).
     */
    @Query("SELECT new com.library.dto.BookAuthorDTO(" +
           "b.id, b.title, b.isbn, b.publicationYear, b.genre, b.price, " +
           "a.id, a.name, a.nationality) " +
           "FROM Book b INNER JOIN b.author a " +
           "WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :authorName, '%'))")
    List<BookAuthorDTO> findBooksByAuthorName(@Param("authorName") String authorName);

    /**
     * Custom JPQL query: find books published after a given year (inner join).
     */
    @Query("SELECT new com.library.dto.BookAuthorDTO(" +
           "b.id, b.title, b.isbn, b.publicationYear, b.genre, b.price, " +
           "a.id, a.name, a.nationality) " +
           "FROM Book b INNER JOIN b.author a " +
           "WHERE b.publicationYear >= :year " +
           "ORDER BY b.publicationYear DESC")
    List<BookAuthorDTO> findBooksPublishedAfter(@Param("year") Integer year);

    /**
     * Check if a book with the given ISBN already exists (excluding a specific ID for updates).
     */
    @Query("SELECT COUNT(b) > 0 FROM Book b WHERE b.isbn = :isbn AND b.id <> :excludeId")
    boolean existsByIsbnAndIdNot(@Param("isbn") String isbn, @Param("excludeId") Long excludeId);
}
