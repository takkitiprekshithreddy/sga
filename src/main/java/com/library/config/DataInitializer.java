package com.library.config;

import com.library.entity.Author;
import com.library.entity.Book;
import com.library.repository.AuthorRepository;
import com.library.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Data Initializer — populates the database with 10 Authors and 10 Books on startup.
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner loadData(AuthorRepository authorRepository, BookRepository bookRepository) {
        return args -> {
            // ---- Create 10 Authors ----
            Author a1 = authorRepository.save(new Author("George Orwell",     "British",   1903, "Known for dystopian fiction and sharp political commentary."));
            Author a2 = authorRepository.save(new Author("J.K. Rowling",      "British",   1965, "Author of the beloved Harry Potter fantasy series."));
            Author a3 = authorRepository.save(new Author("F. Scott Fitzgerald","American", 1896, "Captured the spirit of the Jazz Age in his novels."));
            Author a4 = authorRepository.save(new Author("Harper Lee",         "American", 1926, "Pulitzer Prize-winning author of To Kill a Mockingbird."));
            Author a5 = authorRepository.save(new Author("Gabriel García Márquez","Colombian",1927,"Nobel laureate, pioneer of magical realism."));
            Author a6 = authorRepository.save(new Author("Toni Morrison",      "American", 1931, "Nobel Prize winner known for Beloved and Song of Solomon."));
            Author a7 = authorRepository.save(new Author("Leo Tolstoy",        "Russian",  1828, "One of the greatest novelists of all time."));
            Author a8 = authorRepository.save(new Author("Jane Austen",        "British",  1775, "Master of social commentary through romantic fiction."));
            Author a9 = authorRepository.save(new Author("Fyodor Dostoevsky", "Russian",  1821, "Explored psychological depth in Crime and Punishment."));
            Author a10 = authorRepository.save(new Author("Mark Twain",        "American", 1835, "Father of American literature and satirist."));

            // ---- Create 10 Books ----
            bookRepository.save(new Book("1984",                         "978-0451524935", 1949, "Dystopian",   9.99,  a1));
            bookRepository.save(new Book("Animal Farm",                  "978-0451526342", 1945, "Satire",      7.99,  a1));
            bookRepository.save(new Book("Harry Potter and the Sorcerer's Stone","978-0439708180",1997,"Fantasy",12.99, a2));
            bookRepository.save(new Book("The Great Gatsby",             "978-0743273565", 1925, "Classic",     10.99, a3));
            bookRepository.save(new Book("To Kill a Mockingbird",        "978-0061935466", 1960, "Fiction",     11.99, a4));
            bookRepository.save(new Book("One Hundred Years of Solitude","978-0060883287", 1967, "Magical Realism",14.99,a5));
            bookRepository.save(new Book("Beloved",                      "978-1400033416", 1987, "Historical Fiction",13.99,a6));
            bookRepository.save(new Book("War and Peace",                "978-1400079988", 1869, "Historical Fiction",18.99,a7));
            bookRepository.save(new Book("Pride and Prejudice",          "978-0141439518", 1813, "Romance",     8.99,  a8));
            bookRepository.save(new Book("Crime and Punishment",         "978-0143058144", 1866, "Psychological Fiction",11.49,a9));

            System.out.println("✅ Sample data loaded: 10 Authors and 10 Books.");
        };
    }
}
