package library.service;

import library.dto.AdminLoanDTO;
import library.dto.LoanDTO;
import library.model.*;
import library.repository.BookRepository;
import library.repository.LoanRepository;
import library.repository.MemberRepository;
import library.repository.NotificationRepository;
import library.service.FineService;

import java.time.LocalDate;
import java.util.List;

public class LoanService {
    private LoanRepository loanRepository = new LoanRepository();
    private BookRepository bookRepository = new BookRepository();
    private MemberRepository memberRepository = new MemberRepository();
    private NotificationRepository notificationRepository = new NotificationRepository();
    private FineService fineService = new FineService();

    public void borrowBookByIsbn(int memberId, String isbn) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN får inte vara tomt.");
        }

        if (fineService.hasPendingFines(memberId)) {
            throw new IllegalStateException("Du kan inte låna nya böcker eftersom du har obetalda böter.");
        }

        Member member = memberRepository.findById(memberId);

        if (member == null) {
            throw new IllegalArgumentException("Medlemmen hittades inte.");
        }

        int activeLoans = loanRepository.countActiveLoansByMemberId(memberId);

        if (member.getMembershipType() == MembershipType.STANDARD && activeLoans >= 2) {
            throw new IllegalStateException("Standardmedlemmar får ha max 2 pågående lån.");
        }

        BookLoanInfo book = bookRepository.findBookByIsbn(isbn);

        if (book == null) {
            throw new IllegalArgumentException("Ingen bok hittades med detta ISBN.");
        }

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("Boken är inte tillgänglig.");
        }

        LocalDate loanDate = LocalDate.now();
        int loanDays = member.getMembershipType() == MembershipType.PREMIUM ? 31 : 21;
        LocalDate dueDate = loanDate.plusDays(loanDays);

        loanRepository.createLoan(memberId, book.getId(), loanDate, dueDate);
        bookRepository.decreaseAvailableCopies(book.getId());
    }

    public void returnBookByIsbn(int memberId, String isbn) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN får inte vara tomt.");
        }

        BookLoanInfo book = bookRepository.findBookByIsbn(isbn);

        if (book == null) {
            throw new IllegalArgumentException("Ingen bok hittades med detta ISBN.");
        }

        Loan loan = loanRepository.findActiveLoanByMemberAndBook(memberId, book.getId());

        if (loan == null) {
            throw new IllegalStateException("Du har inget aktivt lån på denna bok.");
        }

        loanRepository.registerReturn(loan.getId(), LocalDate.now());
        bookRepository.increaseAvailableCopies(book.getId());
    }

    public void extendLoan(int memberId, int loanId) {
        if (memberId <= 0 || loanId <= 0) {
            throw new IllegalArgumentException("Ogiltiga ID:n.");
        }

        Loan loan = loanRepository.findLoanById(loanId);

        if (loan == null) {
            throw new IllegalArgumentException("Lånet hittades inte.");
        }

        if (loan.getMemberId() != memberId) {
            throw new IllegalStateException("Du kan bara förlänga dina egna lån.");
        }

        if (loan.getReturnDate() != null) {
            throw new IllegalStateException("Lånet är redan avslutat.");
        }

        LocalDate newDueDate = loan.getDueDate().plusDays(14);

        loanRepository.updateDueDate(loanId, newDueDate);
    }

    public void registerBookReturn(int loanId) {
        if (loanId <= 0) {
            throw new IllegalArgumentException("Ogiltigt loanId.");
        }

        Loan loan = loanRepository.findLoanById(loanId);

        if (loan == null) {
            throw new IllegalArgumentException("Lånet hittades inte.");
        }

        if (loan.getReturnDate() != null) {
            throw new IllegalStateException("Boken är redan returnerad.");
        }

        loanRepository.registerReturn(loanId, LocalDate.now());
        bookRepository.increaseAvailableCopies(loan.getBookId());
    }

    public List<LoanDTO> getActiveLoansByMemberId(int memberId) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        return loanRepository.getActiveLoansByMemberId(memberId);
    }

    public List<LoanDTO> getLoanHistoryByMemberId(int memberId) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        return loanRepository.getLoanHistoryByMemberId(memberId);
    }

    public List<AdminLoanDTO> getAllActiveLoans() {
        return loanRepository.getAllActiveLoans();
    }

    public void sendNotification(int loanId, NotificationType type, String message) {
        if (loanId <= 0) {
            throw new IllegalArgumentException("Ogiltigt loanId.");
        }

        if (type == null) {
            throw new IllegalArgumentException("Typ får inte vara null.");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Meddelandet får inte vara tomt.");
        }

        Loan loan = loanRepository.findLoanById(loanId);

        if (loan == null) {
            throw new IllegalArgumentException("Lånet hittades inte.");
        }

        notificationRepository.createNotification(
                loan.getMemberId(),
                loanId,
                type.getDbValue(),
                message
        );
    }
}