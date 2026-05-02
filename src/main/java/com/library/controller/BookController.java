package com.library.controller;

import com.library.entity.Book;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.service.AuthorService;
import com.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * MVC Controller for Book-related HTTP requests.
 * Handles Create, Read, and Update operations for Books.
 */
@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final AuthorService authorService;

    public BookController(BookService bookService, AuthorService authorService) {
        this.bookService = bookService;
        this.authorService = authorService;
    }

    // ========== READ: List all books (with inner join result) ==========

    /**
     * GET /books — Display all books with their author data (uses inner join query).
     */
    @GetMapping
    public String listBooks(Model model) {
        model.addAttribute("bookAuthorList", bookService.getAllBooksWithAuthors());
        model.addAttribute("pageTitle", "All Books");
        return "books/list";
    }

    // ========== CREATE: Show form ==========

    /**
     * GET /books/new — Show the Add Book form.
     */
    @GetMapping("/new")
    public String showAddBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("authors", authorService.getAllAuthors());
        model.addAttribute("pageTitle", "Add New Book");
        model.addAttribute("formAction", "/books/save");
        model.addAttribute("submitLabel", "Add Book");
        return "books/form";
    }

    // ========== CREATE: Handle submission ==========

    /**
     * POST /books/save — Handle form submission to save a new book.
     * Handles DuplicateResourceException for duplicate ISBN.
     */
    @PostMapping("/save")
    public String saveBook(@Valid @ModelAttribute("book") Book book,
                           BindingResult bindingResult,
                           @RequestParam("authorId") Long authorId,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("authors", authorService.getAllAuthors());
            model.addAttribute("pageTitle", "Add New Book");
            model.addAttribute("formAction", "/books/save");
            model.addAttribute("submitLabel", "Add Book");
            model.addAttribute("selectedAuthorId", authorId);
            return "books/form";
        }
        try {
            bookService.saveBook(book, authorId);
            redirectAttributes.addFlashAttribute("successMessage", "Book '" + book.getTitle() + "' added successfully!");
        } catch (DuplicateResourceException e) {
            model.addAttribute("authors", authorService.getAllAuthors());
            model.addAttribute("pageTitle", "Add New Book");
            model.addAttribute("formAction", "/books/save");
            model.addAttribute("submitLabel", "Add Book");
            model.addAttribute("selectedAuthorId", authorId);
            model.addAttribute("errorMessage", e.getMessage());
            return "books/form";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/books";
    }

    // ========== UPDATE: Show pre-populated form ==========

    /**
     * GET /books/{id}/edit — Show Edit Book form with existing data.
     */
    @GetMapping("/{id}/edit")
    public String showEditBookForm(@PathVariable Long id, Model model,
                                   RedirectAttributes redirectAttributes) {
        try {
            Book book = bookService.getBookById(id);
            model.addAttribute("book", book);
            model.addAttribute("authors", authorService.getAllAuthors());
            model.addAttribute("selectedAuthorId", book.getAuthor().getId());
            model.addAttribute("pageTitle", "Edit Book");
            model.addAttribute("formAction", "/books/" + id + "/update");
            model.addAttribute("submitLabel", "Update Book");
            return "books/form";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/books";
        }
    }

    // ========== UPDATE: Handle submission ==========

    /**
     * POST /books/{id}/update — Handle update form submission.
     */
    @PostMapping("/{id}/update")
    public String updateBook(@PathVariable Long id,
                             @Valid @ModelAttribute("book") Book book,
                             BindingResult bindingResult,
                             @RequestParam("authorId") Long authorId,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("authors", authorService.getAllAuthors());
            model.addAttribute("pageTitle", "Edit Book");
            model.addAttribute("formAction", "/books/" + id + "/update");
            model.addAttribute("submitLabel", "Update Book");
            model.addAttribute("selectedAuthorId", authorId);
            return "books/form";
        }
        try {
            bookService.updateBook(id, book, authorId);
            redirectAttributes.addFlashAttribute("successMessage", "Book updated successfully!");
        } catch (DuplicateResourceException e) {
            model.addAttribute("authors", authorService.getAllAuthors());
            model.addAttribute("pageTitle", "Edit Book");
            model.addAttribute("formAction", "/books/" + id + "/update");
            model.addAttribute("submitLabel", "Update Book");
            model.addAttribute("selectedAuthorId", authorId);
            model.addAttribute("errorMessage", e.getMessage());
            return "books/form";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/books";
    }

    // ========== DELETE ==========

    /**
     * POST /books/{id}/delete — Delete a book.
     */
    @PostMapping("/{id}/delete")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookService.deleteBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Book deleted successfully.");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/books";
    }
}
