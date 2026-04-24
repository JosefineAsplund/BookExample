package library.dto;

import java.time.LocalDate;

public class AdminFineDTO {
    private int fineId;
    private String memberName;
    private int loanId;
    private double amount;
    private LocalDate issuedDate;
    private LocalDate paidDate;
    private String status;

    public AdminFineDTO(int fineId, String memberName, int loanId, double amount,
                        LocalDate issuedDate, LocalDate paidDate, String status) {
        this.fineId = fineId;
        this.memberName = memberName;
        this.loanId = loanId;
        this.amount = amount;
        this.issuedDate = issuedDate;
        this.paidDate = paidDate;
        this.status = status;
    }

    @Override
    public String toString() {
        return "[" + fineId + "] "
                + "Låntagare: " + memberName
                + " | LoanId: " + loanId
                + " | Belopp: " + amount + " kr"
                + " | Utfärdad: " + issuedDate
                + " | Betald: " + (paidDate != null ? paidDate : "-")
                + " | Status: " + status;
    }
}