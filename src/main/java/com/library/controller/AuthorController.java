package com.library.controller;

import com.library.entity.Author;
import com.library.exception.ResourceNotFoundException;
import com.library.service.AuthorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * MVC Controller for Author-related HTTP requests.
 * Handles Create, Read, and Update operations for Authors.
 */
@Controller
@RequestMapping("/authors")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    // ========== READ: List all authors ==========

    /**
     * GET /authors — Display all authors in a table view.
     */
    @GetMapping
    public String listAuthors(Model model) {
        model.addAttribute("authors", authorService.getAllAuthors());
        model.addAttribute("pageTitle", "All Authors");
        return "authors/list";
    }

    // ========== CREATE: Show form ==========

    /**
     * GET /authors/new — Show the Add Author form.
     */
    @GetMapping("/new")
    public String showAddAuthorForm(Model model) {
        model.addAttribute("author", new Author());
        model.addAttribute("pageTitle", "Add New Author");
        model.addAttribute("formAction", "/authors/save");
        model.addAttribute("submitLabel", "Add Author");
        return "authors/form";
    }

    // ========== CREATE: Handle form submission ==========

    /**
     * POST /authors/save — Handle the form submission to add a new author.
     */
    @PostMapping("/save")
    public String saveAuthor(@Valid @ModelAttribute("author") Author author,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Add New Author");
            model.addAttribute("formAction", "/authors/save");
            model.addAttribute("submitLabel", "Add Author");
            return "authors/form";
        }
        try {
            authorService.saveAuthor(author);
            redirectAttributes.addFlashAttribute("successMessage", "Author '" + author.getName() + "' added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to add author: " + e.getMessage());
        }
        return "redirect:/authors";
    }

    // ========== UPDATE: Show pre-populated form ==========

    /**
     * GET /authors/{id}/edit — Show the Edit Author form populated with existing data.
     */
    @GetMapping("/{id}/edit")
    public String showEditAuthorForm(@PathVariable Long id, Model model,
                                     RedirectAttributes redirectAttributes) {
        try {
            Author author = authorService.getAuthorById(id);
            model.addAttribute("author", author);
            model.addAttribute("pageTitle", "Edit Author");
            model.addAttribute("formAction", "/authors/" + id + "/update");
            model.addAttribute("submitLabel", "Update Author");
            return "authors/form";
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/authors";
        }
    }

    // ========== UPDATE: Handle form submission ==========

    /**
     * POST /authors/{id}/update — Handle update form submission.
     */
    @PostMapping("/{id}/update")
    public String updateAuthor(@PathVariable Long id,
                               @Valid @ModelAttribute("author") Author author,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Author");
            model.addAttribute("formAction", "/authors/" + id + "/update");
            model.addAttribute("submitLabel", "Update Author");
            return "authors/form";
        }
        try {
            authorService.updateAuthor(id, author);
            redirectAttributes.addFlashAttribute("successMessage", "Author updated successfully!");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/authors";
    }

    // ========== DELETE ==========

    /**
     * POST /authors/{id}/delete — Delete an author.
     */
    @PostMapping("/{id}/delete")
    public String deleteAuthor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            authorService.deleteAuthor(id);
            redirectAttributes.addFlashAttribute("successMessage", "Author deleted successfully.");
        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete author — they may have books associated.");
        }
        return "redirect:/authors";
    }
}
