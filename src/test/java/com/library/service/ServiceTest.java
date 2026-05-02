package com.library.service;

import com.library.dto.BookAuthorDTO;
import com.library.entity.Author;
import com.library.entity.Book;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.AuthorRepository;
import com.library.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthorService and BookService using Mockito.
 * Repositories are mocked so no database is required.
 */
@ExtendWith(MockitoExtension.class)
class ServiceTest {

    // ========================
    //  AuthorService Tests
    // ========================

    @Mock  private AuthorRepository authorRepository;
    @Mock  private BookRepository   bookRepository;
    @InjectMocks private AuthorService authorService;

    private BookService bookService;

    private Author author1;
    private Author author2;
    private Book   book1;

    @BeforeEach
    void setUp() {
        author1 = new Author("George Orwell", "British", 1903, "Dystopian writer");
        author1.setId(1L);

        author2 = new Author("J.K. Rowling", "British", 1965, "Harry Potter author");
        author2.setId(2L);

        book1 = new Book("1984", "978-0451524935", 1949, "Dystopian", 9.99, author1);
        book1.setId(10L);

        // Manually instantiate BookService with both mocks
        bookService = new BookService(bookRepository, authorService);
    }

    // ----- getAllAuthors -----

    @Test
    @DisplayName("getAllAuthors: should return all authors from repository")
    void testGetAllAuthors() {
        when(authorRepository.findAll()).thenReturn(Arrays.asList(author1, author2));
        List<Author> result = authorService.getAllAuthors();
        assertThat(result).hasSize(2);
        verify(authorRepository, times(1)).findAll();
    }

    // ----- getAuthorById -----

    @Test
    @DisplayName("getAuthorById: should return author when found")
    void testGetAuthorByIdFound() {
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author1));
        Author result = authorService.getAuthorById(1L);
        assertThat(result.getName()).isEqualTo("George Orwell");
    }

    @Test
    @DisplayName("getAuthorById: should throw ResourceNotFoundException when not found")
    void testGetAuthorByIdNotFound() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> authorService.getAuthorById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ----- saveAuthor -----

    @Test
    @DisplayName("saveAuthor: should save and return the author")
    void testSaveAuthor() {
        when(authorRepository.save(author1)).thenReturn(author1);
        Author saved = authorService.saveAuthor(author1);
        assertThat(saved).isNotNull();
        assertThat(saved.getName()).isEqualTo("George Orwell");
        verify(authorRepository).save(author1);
    }

    // ----- updateAuthor -----

    @Test
    @DisplayName("updateAuthor: should update fields of existing author")
    void testUpdateAuthor() {
        Author updatedData = new Author("George Orwell Updated", "British", 1903, "New bio");
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author1));
        when(authorRepository.save(any(Author.class))).thenAnswer(inv -> inv.getArgument(0));

        Author result = authorService.updateAuthor(1L, updatedData);
        assertThat(result.getName()).isEqualTo("George Orwell Updated");
        assertThat(result.getBio()).isEqualTo("New bio");
    }

    @Test
    @DisplayName("updateAuthor: should throw ResourceNotFoundException for missing author")
    void testUpdateAuthorNotFound() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());
        Author updatedData = new Author("X", "Y", 2000, "z");
        assertThatThrownBy(() -> authorService.updateAuthor(99L, updatedData))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ----- deleteAuthor -----

    @Test
    @DisplayName("deleteAuthor: should delete existing author")
    void testDeleteAuthor() {
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author1));
        doNothing().when(authorRepository).delete(author1);
        authorService.deleteAuthor(1L);
        verify(authorRepository).delete(author1);
    }

    @Test
    @DisplayName("deleteAuthor: should throw ResourceNotFoundException when author not found")
    void testDeleteAuthorNotFound() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> authorService.deleteAuthor(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ----- searchByName -----

    @Test
    @DisplayName("searchByName: should return matching authors")
    void testSearchByName() {
        when(authorRepository.searchByName("Orwell")).thenReturn(List.of(author1));
        List<Author> result = authorService.searchByName("Orwell");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).contains("Orwell");
    }

    // ========================
    //  BookService Tests
    // ========================

    // ----- getAllBooks -----

    @Test
    @DisplayName("getAllBooks: should return all books")
    void testGetAllBooks() {
        when(bookRepository.findAll()).thenReturn(List.of(book1));
        List<Book> result = bookService.getAllBooks();
        assertThat(result).hasSize(1);
        verify(bookRepository).findAll();
    }

    // ----- getBookById -----

    @Test
    @DisplayName("getBookById: should return book when found")
    void testGetBookByIdFound() {
        when(bookRepository.findById(10L)).thenReturn(Optional.of(book1));
        Book result = bookService.getBookById(10L);
        assertThat(result.getTitle()).isEqualTo("1984");
    }

    @Test
    @DisplayName("getBookById: should throw ResourceNotFoundException when not found")
    void testGetBookByIdNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ----- saveBook -----

    @Test
    @DisplayName("saveBook: should save book with valid author")
    void testSaveBook() {
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author1));
        when(bookRepository.findByIsbn("978-0451524935")).thenReturn(Optional.empty());
        when(bookRepository.save(any(Book.class))).thenReturn(book1);

        Book saved = bookService.saveBook(book1, 1L);
        assertThat(saved).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("1984");
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    @DisplayName("saveBook: should throw DuplicateResourceException for duplicate ISBN")
    void testSaveBookDuplicateIsbn() {
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author1));
        when(bookRepository.findByIsbn("978-0451524935")).thenReturn(Optional.of(book1));

        Book newBook = new Book("Another Book", "978-0451524935", 2000, "Fiction", 5.0, null);
        assertThatThrownBy(() -> bookService.saveBook(newBook, 1L))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("978-0451524935");
    }

    @Test
    @DisplayName("saveBook: should throw ResourceNotFoundException for invalid author")
    void testSaveBookInvalidAuthor() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> bookService.saveBook(book1, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ----- updateBook -----

    @Test
    @DisplayName("updateBook: should update book fields")
    void testUpdateBook() {
        Book updatedData = new Book("Nineteen Eighty-Four", "978-0451524935", 1949, "Dystopian", 14.99, null);

        when(bookRepository.findById(10L)).thenReturn(Optional.of(book1));
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author1));
        when(bookRepository.existsByIsbnAndIdNot("978-0451524935", 10L)).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Book result = bookService.updateBook(10L, updatedData, 1L);
        assertThat(result.getTitle()).isEqualTo("Nineteen Eighty-Four");
        assertThat(result.getPrice()).isEqualTo(14.99);
    }

    @Test
    @DisplayName("updateBook: should throw DuplicateResourceException when ISBN belongs to another book")
    void testUpdateBookDuplicateIsbn() {
        Book updatedData = new Book("1984 New", "978-CONFLICT", 1949, "Dystopian", 9.99, null);

        when(bookRepository.findById(10L)).thenReturn(Optional.of(book1));
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author1));
        when(bookRepository.existsByIsbnAndIdNot("978-CONFLICT", 10L)).thenReturn(true);

        assertThatThrownBy(() -> bookService.updateBook(10L, updatedData, 1L))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("978-CONFLICT");
    }

    // ----- getAllBooksWithAuthors -----

    @Test
    @DisplayName("getAllBooksWithAuthors: should return inner join DTO list")
    void testGetAllBooksWithAuthors() {
        BookAuthorDTO dto = new BookAuthorDTO(10L, "1984", "978-0451524935", 1949,
                "Dystopian", 9.99, 1L, "George Orwell", "British");
        when(bookRepository.findAllBooksWithAuthors()).thenReturn(List.of(dto));

        List<BookAuthorDTO> result = bookService.getAllBooksWithAuthors();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAuthorName()).isEqualTo("George Orwell");
        assertThat(result.get(0).getBookTitle()).isEqualTo("1984");
    }

    // ----- deleteBook -----

    @Test
    @DisplayName("deleteBook: should delete existing book")
    void testDeleteBook() {
        when(bookRepository.findById(10L)).thenReturn(Optional.of(book1));
        doNothing().when(bookRepository).delete(book1);
        bookService.deleteBook(10L);
        verify(bookRepository).delete(book1);
    }

    @Test
    @DisplayName("deleteBook: should throw ResourceNotFoundException when book not found")
    void testDeleteBookNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> bookService.deleteBook(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
