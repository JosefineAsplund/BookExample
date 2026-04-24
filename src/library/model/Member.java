package library.model;

import java.time.LocalDate;

public class Member {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private LocalDate membershipDate;
    private MembershipType membershipType;
    private MembershipStatus status;

    public Member(int id, String firstName, String lastName, String email, String password,
                  LocalDate membershipDate, MembershipType membershipType, MembershipStatus status) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.membershipDate = membershipDate;
        this.membershipType = membershipType;
        this.status = status;
    }

    public Member(String firstName, String lastName, String email, String password,
                  LocalDate membershipDate, MembershipType membershipType, MembershipStatus status) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.membershipDate = membershipDate;
        this.membershipType = membershipType;
        this.status = status;
    }


    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public LocalDate getMembershipDate() {
        return membershipDate;
    }

    public MembershipType getMembershipType() {
        return membershipType;
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setMembershipType(MembershipType membershipType) {
        this.membershipType = membershipType;
    }

    public void setStatus(MembershipStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + firstName + " " + lastName +
                " | Email: " + email +
                " | Medlem sedan: " + membershipDate +
                " | Medlemskapstyp: " + membershipType +
                " | Status: " + status;
    }
}