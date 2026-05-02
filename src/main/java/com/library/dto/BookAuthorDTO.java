package com.library.dto;

/**
 * DTO to hold the result of the inner join query between Books and Authors.
 */
public class BookAuthorDTO {

    private Long bookId;
    private String bookTitle;
    private String isbn;
    private Integer publicationYear;
    private String genre;
    private Double price;
    private Long authorId;
    private String authorName;
    private String authorNationality;

    // ---- Constructor ----
    public BookAuthorDTO(Long bookId, String bookTitle, String isbn,
                         Integer publicationYear, String genre, Double price,
                         Long authorId, String authorName, String authorNationality) {
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.isbn = isbn;
        this.publicationYear = publicationYear;
        this.genre = genre;
        this.price = price;
        this.authorId = authorId;
        this.authorName = authorName;
        this.authorNationality = authorNationality;
    }

    // ---- Getters & Setters ----
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public Integer getPublicationYear() { return publicationYear; }
    public void setPublicationYear(Integer publicationYear) { this.publicationYear = publicationYear; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorNationality() { return authorNationality; }
    public void setAuthorNationality(String authorNationality) { this.authorNationality = authorNationality; }
}
