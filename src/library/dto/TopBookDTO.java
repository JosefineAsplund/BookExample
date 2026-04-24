package library.dto;

public class TopBookDTO {
    private String title;
    private int loanCount;

    public TopBookDTO(String title, int loanCount) {
        this.title = title;
        this.loanCount = loanCount;
    }

    @Override
    public String toString() {
        return title + " | Antal lån: " + loanCount;
    }
}