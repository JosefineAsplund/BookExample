package library.model;

import java.util.List;

public class Book {
    private int id;
    private String title;
    private String isbn;
    private int yearPublished;
    private int availableCopies;
    private String summary;
    private String language;
    private int pageCount;
    private List<Author> authors;
    private List<Category> categories;

    public Book(int id, String title, String isbn, int yearPublished, int availableCopies,
                String summary, String language, int pageCount,
                List<Author> authors, List<Category> categories) {
        this.id = id;
        this.title = title;
        this.isbn = isbn;
        this.yearPublished = yearPublished;
        this.availableCopies = availableCopies;
        this.summary = summary;
        this.language = language;
        this.pageCount = pageCount;
        this.authors = authors;
        this.categories = categories;
    }

    public Book(String title,String isbn, int yearPublished, int availableCopies,
                String summary, String language, int pageCount,
                List<Author> authors, List<Category> categories) {
        this.title = title;
        this.isbn = isbn;
        this.yearPublished = yearPublished;
        this.availableCopies = availableCopies;
        this.summary = summary;
        this.language = language;
        this.pageCount = pageCount;
        this.authors = authors;
        this.categories = categories;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getIsbn() { return isbn;};

    public int getYearPublished() {
        return yearPublished;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public String getSummary() {
        return summary;
    }

    public String getLanguage() {
        return language;
    }

    public int getPageCount() {
        return pageCount;
    }

    public List<Author> getAuthors() {
        return authors;
    }

    public List<Category> getCategories() {
        return categories;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setYearPublished(int yearPublished) {
        this.yearPublished = yearPublished;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public void setAuthors(List<Author> authors) {
        this.authors = authors;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
    }
}


