package library.model;

import java.time.LocalDate;

public class Author {
    private int id;
    private String firstName;
    private String lastName;
    private String nationality;
    private LocalDate birthdate;

    public Author(int id, String firstName, String lastName, String nationality, LocalDate birthdate) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationality = nationality;
        this.birthdate = birthdate;

    }

    public Author(String firstName, String lastName, String nationality, LocalDate birthdate) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationality = nationality;
        this.birthdate = birthdate;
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

    public String getNationality() {
        return nationality;
    }

    public LocalDate getBirthdate() {
        return birthdate;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public void setBirthdate(LocalDate birthdate) {
        this.birthdate = birthdate;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + getFullName()
                + " | Nationalitet: " + nationality
                + " | Födelsedatum: " + birthdate;
    }
}