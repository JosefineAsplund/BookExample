package library.service;

import library.model.Member;
import library.model.MembershipStatus;
import library.model.MembershipType;
import library.repository.MemberRepository;

import java.time.LocalDate;
import java.util.List;


public class MemberService {
    private MemberRepository memberRepository = new MemberRepository();

    public Member loginMember(String email, String password) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email får inte vara tom.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Lösenord får inte vara tomt.");
        }

        Member member = memberRepository.findByEmailAndPassword(email, password);

        if (member == null) {
            return null;
        }

        if (member.getStatus() != MembershipStatus.ACTIVE) {
            throw new IllegalStateException("Kontot är spärrat eller inaktivt.");
        }

        return member;
    }
    public boolean isAdminLogin(String email, String password) {
        return email.equalsIgnoreCase("admin@library.se")
                && password.equals("admin123");
    }

    public List<Member> getAllMembers() {
        return memberRepository.getAllMembers();
    }

    public boolean hasMembers() {
        return !memberRepository.getAllMembers().isEmpty();
    }

    public List<Member> searchMember(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Sökord får inte vara tomt.");
        }

        return memberRepository.searchMember(keyword);
    }
    public void updateMemberStatus(int memberId, MembershipStatus status) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        if (status == null) {
            throw new IllegalArgumentException("Status får inte vara null.");
        }

        memberRepository.updateMemberStatus(memberId, status);
    }
    public void addMember(String firstName, String lastName, String email,
                          String password, String membershipTypeInput) {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("Förnamn får inte vara tomt.");
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Efternamn får inte vara tomt.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email får inte vara tom.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Lösenord får inte vara tomt.");
        }

        MembershipType membershipType;
        try {
            membershipType = MembershipType.valueOf(membershipTypeInput.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Ogiltig medlemskapstyp. Ange STANDARD eller PREMIUM.");
        }

        Member member = new Member(
                firstName,
                lastName,
                email,
                password,
                LocalDate.now(),
                membershipType,
                MembershipStatus.ACTIVE
        );

        memberRepository.addMember(member);
    }

    public void updateMembershipType(int memberId, MembershipType membershipType) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        memberRepository.updateMembershipType(memberId, membershipType);
    }

    public void updateName(int memberId, String firstName, String lastName) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("Förnamn får inte vara tomt.");
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Efternamn får inte vara tomt.");
        }

        memberRepository.updateName(memberId, firstName, lastName);
    }

    public void deactivateProfile(int memberId) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        memberRepository.deactivateProfile(memberId);
    }

    public void deleteMember(int memberId) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        memberRepository.deleteMember(memberId);
    }
}