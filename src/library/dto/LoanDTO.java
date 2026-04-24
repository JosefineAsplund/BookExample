package library.dto;

import java.time.LocalDate;

public class LoanDTO {
    private int loanId;
    private String title;
    private String isbn;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    public LoanDTO(int loanId, String title, String isbn,
                   LocalDate loanDate, LocalDate dueDate, LocalDate returnDate) {
        this.loanId = loanId;
        this.title = title;
        this.isbn = isbn;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    @Override
    public String toString() {
        return "LoanId: " + loanId
                + " | Titel: " + title
                + " | ISBN: " + isbn
                + " | Lånedatum: " + loanDate
                + " | Förfallodatum: " + dueDate
                + " | Returdatum: " + returnDate;
    }
}