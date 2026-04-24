package library.model;

import java.time.LocalDate;

public class Fine {
    private int id;
    private int loanId;
    private double amount;
    private LocalDate issuedDate;
    private LocalDate paidDate;
    private String status;

    public Fine(int id, int loanId, double amount, LocalDate issuedDate, LocalDate paidDate, String status) {
        this.id = id;
        this.loanId = loanId;
        this.amount = amount;
        this.issuedDate = issuedDate;
        this.paidDate = paidDate;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getLoanId() {
        return loanId;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public LocalDate getPaidDate() {
        return paidDate;
    }

    public String getStatus() {
        return status;
    }

    public boolean isPending() {
        return "pending".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "[" + id + "] "
                + "LoanId: " + loanId
                + " | Belopp: " + amount
                + " | Utfärdad: " + issuedDate
                + " | Betald: " + (paidDate != null ? paidDate : "-")
                + " | Status: " + status;
    }
}