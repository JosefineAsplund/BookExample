package library.service;

import library.model.Author;
import library.repository.AuthorRepository;

import java.time.LocalDate;
import java.util.List;

public class AuthorService {
    private AuthorRepository authorRepository = new AuthorRepository();

    public List<Author> getAllAuthors() {
        return authorRepository.getAllAuthors();
    }

    public Author getAuthorById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Ogiltigt authorId.");
        }

        return authorRepository.findById(id);
    }

    public void addNewAuthor(String firstName, String lastName, String nationality, LocalDate birthdate) {
        validateAuthorData(firstName, lastName, nationality, birthdate);

        Author author = new Author(firstName, lastName, nationality, birthdate);
        authorRepository.addNewAuthor(author);
    }

    public void updateAuthor(Author author) {
        if (author == null) {
            throw new IllegalArgumentException("Författaren saknas.");
        }

        if (author.getId() <= 0) {
            throw new IllegalArgumentException("Ogiltigt authorId.");
        }

        validateAuthorData(author.getFirstName(), author.getLastName(), author.getNationality(), author.getBirthdate());

        authorRepository.updateAuthor(author);
    }

    private void validateAuthorData(String firstName, String lastName, String nationality, LocalDate birthdate) {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("Förnamn får inte vara tomt.");
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Efternamn får inte vara tomt.");
        }

        if (nationality == null || nationality.isBlank()) {
            throw new IllegalArgumentException("Nationalitet får inte vara tom.");
        }

        if (birthdate == null) {
            throw new IllegalArgumentException("Födelsedatum måste anges.");
        }

        if (birthdate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Födelsedatum kan inte ligga i framtiden.");
        }
    }
}