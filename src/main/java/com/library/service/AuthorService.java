package com.library.service;

import com.library.entity.Author;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.AuthorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for Author business logic.
 * Handles all operations related to Authors and coordinates with AuthorRepository.
 */
@Service
@Transactional
public class AuthorService {

    private final AuthorRepository authorRepository;

    // Constructor injection (preferred over field injection)
    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    /**
     * Retrieve all authors from the database.
     */
    @Transactional(readOnly = true)
    public List<Author> getAllAuthors() {
        return authorRepository.findAll();
    }

    /**
     * Retrieve a single author by ID.
     * Throws ResourceNotFoundException if not found.
     */
    @Transactional(readOnly = true)
    public Author getAuthorById(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author", id));
    }

    /**
     * Save a new author to the database.
     */
    public Author saveAuthor(Author author) {
        return authorRepository.save(author);
    }

    /**
     * Update an existing author's details.
     * Throws ResourceNotFoundException if the author doesn't exist.
     */
    public Author updateAuthor(Long id, Author updatedAuthor) {
        Author existing = getAuthorById(id);
        existing.setName(updatedAuthor.getName());
        existing.setNationality(updatedAuthor.getNationality());
        existing.setBirthYear(updatedAuthor.getBirthYear());
        existing.setBio(updatedAuthor.getBio());
        return authorRepository.save(existing);
    }

    /**
     * Delete an author by ID.
     * Throws ResourceNotFoundException if the author doesn't exist.
     */
    public void deleteAuthor(Long id) {
        Author existing = getAuthorById(id);
        authorRepository.delete(existing);
    }

    /**
     * Search authors by name keyword.
     */
    @Transactional(readOnly = true)
    public List<Author> searchByName(String keyword) {
        return authorRepository.searchByName(keyword);
    }

    /**
     * Find all authors who have at least one book.
     */
    @Transactional(readOnly = true)
    public List<Author> getAuthorsWithBooks() {
        return authorRepository.findAuthorsWithBooks();
    }
}
