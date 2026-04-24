package library.model;

public class BookLoanInfo {
    private int id;
    private String title;
    private String isbn;
    private int availableCopies;

    public BookLoanInfo(int id, String title, String isbn, int availableCopies) {
        this.id = id;
        this.title = title;
        this.isbn = isbn;
        this.availableCopies = availableCopies;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }
}