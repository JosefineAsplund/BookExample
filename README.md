# Library Management System

Ett skolprojekt i kursen **Objektorienterad analys och design** med fokus på att bygga ett konsolbaserat bibliotekssystem med tydlig arkitektur och databasintegration.

Applikationen är byggd i **Java** och använder **JDBC** för att kommunicera med en **MySQL-databas**.

Systemet innehåller både grundläggande CRUD-funktionalitet och mer avancerad affärslogik såsom lånevillkor, böter och notifikationer.

---
# Funktioner/Menystruktur

```
Start
└─ Huvudmeny
├─ Utforska böcker
│   ├─ Se alla tillgängliga böcker
│   ├─ Visa böcker per kategori
│   ├─ Sök böcker
│   └─ Visa topplistan
│
├─ Låntagare
│   ├─ Min profil
│   │   ├─ Se profil
│   │   ├─ Ändra medlemskapstyp
│   │   ├─ Byt namn
│   │   └─ Inaktivera profil
│   │
│   ├─ Mina lån
│   │   ├─ Låna bok
│   │   ├─ Returnera bok
│   │   ├─ Förläng lån
│   │   ├─ Se pågående lån
│   │   └─ Se lånhistorik
│   │
│   ├─ Mina notifikationer
│   │
│   └─ Böter
│
└─ Bibliotekarie
    ├─ Böcker
    │   ├─ Visa alla böcker
    │   ├─ Lägg till bok
    │   ├─ Redigera bok
    │   └─ Ta bort bok
    │
    ├─ Författare
    │   ├─ Visa alla författare
    │   ├─ Lägg till författare
    │   └─ Redigera författare
    │
    ├─ Låntagare
    │   ├─ Visa alla låntagare
    │   ├─ Sök låntagare
    │   ├─ Ändra medlemsstatus
    │   ├─ Lägg till ny låntagare
    │   └─ Ta bort låntagare
    │
    └─ Lån
        ├─ Se alla pågående lån
        ├─ Se alla böter
        ├─ Skicka notifikation till låntagare
        └─ Registrera retur av bok
```
---

## Projektstruktur

```
src
└── library
├── config
│ └── DatabaseConnection.java
│
├── controller
│ ├── AuthorController.java
│ ├── BookController.java
│ ├── LoanController.java
│ ├── MainController.java
│ └── MemberController.java
│
├── dto
│ ├── AdminFineDTO.java
│ ├── AdminLoanDTO.java
│ ├── BookDTO.java
│ ├── LoanDTO.java
│ └── TopBookDTO.java
│
├── model
│ ├── Author.java
│ ├── Book.java
│ ├── BookLoanInfo.java
│ ├── Category.java
│ ├── Fine.java
│ ├── Loan.java
│ ├── Member.java
│ ├── MembershipStatus.java (enum)
│ ├── MembershipType.java (enum)
│ ├── Notification.java
│ └── NotificationType.java (enum)
│
├── repository
│ ├── AuthorRepository.java
│ ├── BookRepository.java
│ ├── CategoryRepository.java
│ ├── FineRepository.java
│ ├── LoanRepository.java
│ ├── MemberRepository.java
│ └── NotificationRepository.java
│
├── service
│ ├── AuthorService.java
│ ├── BookService.java
│ ├── CategoryService.java
│ ├── FineService.java
│ ├── LoanService.java
│ ├── MemberService.java
│ └── NotificationService.java
│
└── Main.java
```

---

## Arkitektur

Projektet följer en **trelagersarkitektur**:

- **Controller** - hanterar menyer och användarinput
- **Service** - innehåller affärslogik (t.ex. lånevillkor, böter)
- **Repository** - hanterar all databasinteraktion

DTO används vid behov för att presentera data på ett annat sätt än modellen.
Denna uppdelning gör koden mer lättläst, testbar och enkel att underhålla.

---

## Databas

Systemet använder en relationsdatabas med följande tabeller:

- `members`
- `books`
- `authors`
- `categories`
- `loans`
- `notifications`
- `fines`

Many-to-many relationer hanteras via:

- `book_authors`
- `book_categories`

---

## Starta applikationen

1. Öppna projektet i IntelliJ
2. Säkerställ att databasen är korrekt konfigurerad
3. Kör `Main.java`
4. Följ instruktionerna i konsolen

---

## Inloggning

Systemet använder `email` och `password` för inloggning.

### Låntagare

- Ange giltigt `email` och `password` som finns i databasen
- Du får tillgång till låntagarfunktioner

### Bibliotekarie

- Logga in med `email: admin@library.se` och `password: admin123`
- Du får tillgång till administrativa funktioner

---
## Bokhantering

- Bibliotekarier kan:
    - Skapa nya böcker
    - Redigera befintliga böcker
    - Ta bort böcker
- Böcker kopplas till:
    - Författare
    - Kategorier
- Many-to-many relationer hanteras via kopplingstabeller
---
## Lån

- Medlemmar kan låna böcker via ISBN
- Lån får ett förfallodatum beroende på medlemskap
- Medlemmar kan:
    - Returnera böcker
    - Förlänga lån
    - Se aktiva lån
    - Se lånhistorik
---

## Notifikationer

- Bibliotekarien kan skicka notifikationer kopplade till lån
- Exempel: påminnelser, förseningsvarningar
- Medlemmar kan se sina notifikationer
- Notifikationer markeras som lästa efter visning

---

## Böter

- Böter utfärdas vid försenade lån
- Medlemmar med obetalda böter kan inte låna nya böcker
- Medlemmar kan se sina egna böter
- Bibliotekarier kan se alla böter

---

## Designval

- Affärslogik ligger i service-lagret
- DTO används för att separera presentation från modell
- Enums används för fasta värden (medlemstyper, medlemsstatus och notifikationstyper)
- Listor används för att hantera many-to-many relationer

---

## Begränsningar

- Konsolbaserad applikation (ingen GUI)
- Enkel rollhantering
- Böter uppdateras inte dynamiskt över tid

---

### Författare

Skolprojekt utvecklat av Josefine Asplund som del av Java backend i Fullstack utbildning.