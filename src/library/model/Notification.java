package library.model;

import java.time.LocalDate;

public class Notification {
    private int id;
    private int memberId;
    private int loanId;
    private String type;
    private String message;
    private LocalDate sentDate;
    private boolean isRead;

    public Notification(int id, int memberId, int loanId, String type,
                        String message, LocalDate sentDate, boolean isRead) {
        this.id = id;
        this.memberId = memberId;
        this.loanId = loanId;
        this.type = type;
        this.message = message;
        this.sentDate = sentDate;
        this.isRead = isRead;
    }

    public int getId() {
        return id;
    }

    public int getMemberId() {
        return memberId;
    }

    public int getLoanId() {
        return loanId;
    }

    public String getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public LocalDate getSentDate() {
        return sentDate;
    }

    public boolean isRead() {
        return isRead;
    }

    @Override
    public String toString() {
        return "[" + id + "] "
                + "Typ: " + type
                + " | Meddelande: " + message
                + " | Skickad: " + sentDate
                + " | Läst: " + (isRead ? "Ja" : "Nej");
    }
}