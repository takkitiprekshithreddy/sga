package com.library.repository;

import com.library.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Author entity.
 * Extends JpaRepository to inherit standard CRUD operations.
 */
@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    /**
     * Find authors by nationality (case-insensitive).
     */
    List<Author> findByNationalityIgnoreCase(String nationality);

    /**
     * Find an author by name (exact match, case-insensitive).
     */
    Optional<Author> findByNameIgnoreCase(String name);

    /**
     * Custom JPQL query: find all authors who have at least one book.
     */
    @Query("SELECT DISTINCT a FROM Author a JOIN a.books b")
    List<Author> findAuthorsWithBooks();

    /**
     * Custom JPQL query: search authors by name containing keyword.
     */
    @Query("SELECT a FROM Author a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Author> searchByName(@Param("keyword") String keyword);
}
