package com.library.service;

import com.library.dto.BookAuthorDTO;
import com.library.entity.Author;
import com.library.entity.Book;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for Book business logic.
 * Handles all CRUD operations for Books and coordinates with BookRepository.
 * Catches DataIntegrityViolationExceptions (e.g. duplicate ISBN) and re-throws
 * as DuplicateResourceException for clean handling in the controller.
 */
@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorService authorService;

    public BookService(BookRepository bookRepository, AuthorService authorService) {
        this.bookRepository = bookRepository;
        this.authorService = authorService;
    }

    /**
     * Retrieve all books.
     */
    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    /**
     * Retrieve a single book by ID.
     */
    @Transactional(readOnly = true)
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }

    /**
     * Save a new book. Validates that the author exists and ISBN is not duplicate.
     * Throws DuplicateResourceException on ISBN collision.
     */
    public Book saveBook(Book book, Long authorId) {
        Author author = authorService.getAuthorById(authorId);

        // Check for duplicate ISBN
        bookRepository.findByIsbn(book.getIsbn()).ifPresent(existing -> {
            throw new DuplicateResourceException("A book with ISBN '" + book.getIsbn() + "' already exists.");
        });

        book.setAuthor(author);
        try {
            return bookRepository.save(book);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateResourceException("Data integrity violation: " + e.getMostSpecificCause().getMessage());
        }
    }

    /**
     * Update an existing book.
     * Validates ISBN uniqueness (excluding current book's own ID).
     */
    public Book updateBook(Long id, Book updatedBook, Long authorId) {
        Book existing = getBookById(id);
        Author author = authorService.getAuthorById(authorId);

        // Check if new ISBN conflicts with another book
        if (bookRepository.existsByIsbnAndIdNot(updatedBook.getIsbn(), id)) {
            throw new DuplicateResourceException("A book with ISBN '" + updatedBook.getIsbn() + "' already exists.");
        }

        existing.setTitle(updatedBook.getTitle());
        existing.setIsbn(updatedBook.getIsbn());
        existing.setPublicationYear(updatedBook.getPublicationYear());
        existing.setGenre(updatedBook.getGenre());
        existing.setPrice(updatedBook.getPrice());
        existing.setAuthor(author);

        try {
            return bookRepository.save(existing);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateResourceException("Data integrity violation: " + e.getMostSpecificCause().getMessage());
        }
    }

    /**
     * Delete a book by ID.
     */
    public void deleteBook(Long id) {
        Book existing = getBookById(id);
        bookRepository.delete(existing);
    }

    /**
     * Get all books joined with their authors (inner join result).
     */
    @Transactional(readOnly = true)
    public List<BookAuthorDTO> getAllBooksWithAuthors() {
        return bookRepository.findAllBooksWithAuthors();
    }

    /**
     * Get books by author name (uses inner join query).
     */
    @Transactional(readOnly = true)
    public List<BookAuthorDTO> getBooksByAuthorName(String authorName) {
        return bookRepository.findBooksByAuthorName(authorName);
    }

    /**
     * Get books by author ID.
     */
    @Transactional(readOnly = true)
    public List<Book> getBooksByAuthorId(Long authorId) {
        return bookRepository.findByAuthorId(authorId);
    }
}
