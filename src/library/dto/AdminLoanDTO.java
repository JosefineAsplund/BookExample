package library.dto;

import java.time.LocalDate;

public class AdminLoanDTO {
    private int loanId;
    private String memberName;
    private String title;
    private String isbn;
    private LocalDate loanDate;
    private LocalDate dueDate;

    public AdminLoanDTO(int loanId, String memberName, String title, String isbn,
                              LocalDate loanDate, LocalDate dueDate) {
        this.loanId = loanId;
        this.memberName = memberName;
        this.title = title;
        this.isbn = isbn;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
    }

    @Override
    public String toString() {
        return "LoanId: " + loanId
                + " | Låntagare: " + memberName
                + " | Titel: " + title
                + " | ISBN: " + isbn
                + " | Lånedatum: " + loanDate
                + " | Förfallodatum: " + dueDate;
    }
}