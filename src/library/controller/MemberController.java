package library.controller;

import library.model.Member;
import library.model.Notification;
import library.model.MembershipStatus;
import library.model.MembershipType;
import library.service.MemberService;
import library.service.NotificationService;
import library.model.Fine;
import library.service.FineService;

import java.util.List;
import java.util.Scanner;

import static library.controller.LoanController.loansMenu;

public class MemberController {

    private static Scanner scanner = new Scanner(System.in);
    private static MemberService memberService = new MemberService();
    private static NotificationService notificationService = new NotificationService();
    private static FineService fineService = new FineService();

    public static void loginMenu() {
        System.out.println("\n=== Logga in ===");

        int attempts = 0;
        int maxAttempts = 3;

        while (attempts < maxAttempts) {
            try {
                System.out.print("Email: ");
                String email = scanner.nextLine().trim();

                System.out.print("Lösenord: ");
                String password = scanner.nextLine().trim();

                if (memberService.isAdminLogin(email, password)) {
                    System.out.println("Admin inloggad.");
                    MainController.librarianMenu();
                    return;
                }

                Member member = memberService.loginMember(email, password);

                if (member != null) {
                    System.out.println("Välkommen " + member.getFirstName() + "!");
                    membersMenu(member);
                    return;
                }

                attempts++;
                int remaining = maxAttempts - attempts;

                if (remaining > 0) {
                    System.out.println("Fel email eller lösenord. Försök igen (" + remaining + " försök kvar).");
                } else {
                    System.out.println("För många misslyckade försök. Tillbaka till huvudmenyn.");
                }

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
                return;
            }
        }
    }

    public static void membersMenu(Member loggedInMember) {
        boolean running = true;

        while (running) {
            printMembersMenu(loggedInMember);
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    if (profileMenu(loggedInMember)) {
                        running = false;
                    }
                    break;
                case "2":
                    loansMenu(loggedInMember);
                    break;
                case "3":
                    showNotifications(loggedInMember);
                    break;
                case "4":
                    showMyFines(loggedInMember);
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val.");
            }
        }
    }

    private static void printMembersMenu(Member loggedInMember) {
        System.out.println("\n=== Låntagare ===");
        System.out.println("Inloggad som: " + loggedInMember.getFirstName() + " " + loggedInMember.getLastName());
        System.out.println("1. Profil");
        System.out.println("2. Lån");
        System.out.println("3. Notifikationer");
        System.out.println("4. Böter");
        System.out.println("0. Logga ut");
        System.out.print("Välj: ");
    }
    private static boolean profileMenu(Member loggedInMember) {
        boolean running = true;

        while (running) {
            System.out.println("\n=== Profil ===");
            System.out.println("1. Användaruppgifter");
            System.out.println("2. Ändra medlemskapstyp");
            System.out.println("3. Byt namn");
            System.out.println("4. Inaktivera profil");
            System.out.println("0. Tillbaka");
            System.out.print("Välj: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    showMyProfile(loggedInMember);
                    break;
                case "2":
                    changeMembershipType(loggedInMember);
                    break;
                case "3":
                    changeName(loggedInMember);
                    break;
                case "4":
                    if (deactivateProfile(loggedInMember)) {
                        return true;
                    }
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Ogiltigt val.");
            }
        }
        return false;
    }
    private static void showMyProfile(Member loggedInMember) {
        System.out.println("\n=== Användaruppgifter ===");
        System.out.println("ID: " + loggedInMember.getId());
        System.out.println("Förnamn: " + loggedInMember.getFirstName());
        System.out.println("Efternamn: " + loggedInMember.getLastName());
        System.out.println("Email: " + loggedInMember.getEmail());
        System.out.println("Medlemsdatum: " + loggedInMember.getMembershipDate());
        System.out.println("Medlemskapstyp: " + loggedInMember.getMembershipType());
        System.out.println("Status: " + loggedInMember.getStatus());
    }

    private static void changeMembershipType(Member loggedInMember) {

        MembershipType currentType = loggedInMember.getMembershipType();

        if (currentType == MembershipType.STANDARD) {

            System.out.println("\n=== Uppgradera till PREMIUM ===");
            System.out.println("Pris: 19 kr/månad");
            System.out.println("Fördelar: längre lånetid, fler samtidiga lån, prioriterade reservationer");

            System.out.print("Bekräfta uppgradering? (j/n): ");
            String choice = scanner.nextLine().trim();

            if (!choice.equalsIgnoreCase("j")) {
                System.out.println("Uppgradering avbruten.");
                return;
            }

            memberService.updateMembershipType(loggedInMember.getId(), MembershipType.PREMIUM);
            loggedInMember.setMembershipType(MembershipType.PREMIUM);

            System.out.println("Simulerad betalning godkänd.");
            System.out.println("Du är nu PREMIUM-medlem.");

        } else {

            System.out.println("\n=== Nedgradera till STANDARD ===");

            System.out.print("Bekräfta nedgradering? (j/n): ");
            String choice = scanner.nextLine().trim();

            if (!choice.equalsIgnoreCase("j")) {
                System.out.println("Nedgradering avbruten.");
                return;
            }

            memberService.updateMembershipType(loggedInMember.getId(), MembershipType.STANDARD);
            loggedInMember.setMembershipType(MembershipType.STANDARD);

            System.out.println("Du är nu STANDARD-medlem.");
        }
    }

    private static void changeName(Member loggedInMember) {
        try {
            System.out.println("\n=== Byt namn ===");
            System.out.println("Lämna tomt för att behålla nuvarande värde.");

            System.out.print("Förnamn (" + loggedInMember.getFirstName() + "): ");
            String firstName = scanner.nextLine().trim();

            System.out.print("Efternamn (" + loggedInMember.getLastName() + "): ");
            String lastName = scanner.nextLine().trim();

            if (firstName.isBlank() && lastName.isBlank()) {
                System.out.println("Inga ändringar gjordes.");
                return;
            }

            String newFirstName = firstName.isBlank()
                    ? loggedInMember.getFirstName()
                    : firstName;

            String newLastName = lastName.isBlank()
                    ? loggedInMember.getLastName()
                    : lastName;

            memberService.updateName(loggedInMember.getId(), newFirstName, newLastName);

            loggedInMember.setFirstName(newFirstName);
            loggedInMember.setLastName(newLastName);

            System.out.println("Namnet har uppdaterats.");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static boolean deactivateProfile(Member loggedInMember) {
        System.out.println("\n=== Inaktivera profil ===");
        System.out.println("Din profil kommer att sättas som inaktiv.");
        System.out.print("Är du säker? (j/n): ");

        String choice = scanner.nextLine().trim();

        if (!choice.equalsIgnoreCase("j")) {
            System.out.println("Inaktivering avbröts.");
            return false;
        }

        try {
            memberService.deactivateProfile(loggedInMember.getId());
            loggedInMember.setStatus(MembershipStatus.EXPIRED);

            System.out.println("Din profil har inaktiverats.");
            System.out.println("Du loggas nu ut.");
            return true;

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
    private static void showNotifications(Member loggedInMember) {
        try {
            List<Notification> notifications =
                    notificationService.getNotificationsByMemberId(loggedInMember.getId());

            if (notifications.isEmpty()) {
                System.out.println("Du har inga notifikationer.");
                return;
            }

            System.out.println("\n=== Mina notifikationer ===");
            for (Notification notification : notifications) {
                System.out.println(notification);
            }

            notificationService.markAllAsRead(loggedInMember.getId());

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void showMyFines(Member loggedInMember) {
        try {
            List<Fine> fines = fineService.getFinesByMemberId(loggedInMember.getId());

            if (fines.isEmpty()) {
                System.out.println("Du har inga böter.");
                return;
            }

            System.out.println("\n=== Mina böter ===");
            for (Fine fine : fines) {
                System.out.println(fine);
            }

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void manageMembersMenu() {
        boolean running = true;

        while (running) {
            printManageMembersMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    showAllMembers();
                    break;

                case "2":
                    searchMember();
                    break;

                case "3":
                updateMemberStatus();
                    break;

                case "4":
                addMember();
                    break;

                case "5":
                deleteMember();
                    break;

                case "0":
                    running = false;
                    break;

                default:
                    System.out.println("Ogiltigt val, försök igen.");
            }
        }
    }

    private static void printManageMembersMenu() {
        System.out.println("\n=== Hantera låntagare ===");
        System.out.println("1. Visa alla låntagare");
        System.out.println("2. Sök låntagare");
        System.out.println("3. Ändra låntagares status");
        System.out.println("4. Lägg till låntagare");
        System.out.println("5. Ta bort låntagare");
        System.out.println("0. Tillbaka");
        System.out.print("Välj: ");
    }

    public static void showAllMembers() {
        List<Member> members = memberService.getAllMembers();

        if (!memberService.hasMembers()) {
            System.out.println("Inga medlemmar hittades.");
            return;
        }

        System.out.println("\n=== Alla medlemmar ===");
        for (Member member : members) {
            System.out.println(member);
        }
    }

    public static void searchMember() {

        System.out.print("Sök låntagare: ");
        String keyword = scanner.nextLine();

        List<Member> members = memberService.searchMember(keyword);

        if (members.isEmpty()) {

            System.out.println("Inga låntagare matchade sökningen.");
            return;
        }

        System.out.println("\n=== Sökresultat ===");
        for (Member member : members) {
            System.out.println(member);
        }
    }
    private static void updateMemberStatus() {
        try {
            System.out.println("\n=== Ändra medlemsstatus ===");

            System.out.print("Ange memberId: ");
            int memberId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Ange ny status (ACTIVE / EXPIRED / SUSPENDED): ");
            String input = scanner.nextLine().trim().toUpperCase();

            MembershipStatus newStatus = MembershipStatus.valueOf(input);

            memberService.updateMemberStatus(memberId, newStatus);
            System.out.println("Medlemsstatus uppdaterad till " + newStatus + ".");

        } catch (NumberFormatException e) {
            System.out.println("Felaktigt memberId.");
        } catch (IllegalArgumentException e) {
            System.out.println("Ogiltig status. Ange ACTIVE, EXPIRED eller SUSPENDED.");
        }
    }
    public static void addMember() {
        try {
            System.out.print("Förnamn: ");
            String firstName = scanner.nextLine().trim();

            System.out.print("Efternamn: ");
            String lastName = scanner.nextLine().trim();

            System.out.print("Email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Lösenord: ");
            String password = scanner.nextLine().trim();

            System.out.print("Medlemskapstyp (STANDARD/PREMIUM): ");
            String membershipTypeInput = scanner.nextLine().trim();

            memberService.addMember(firstName, lastName, email, password, membershipTypeInput);

            System.out.println("Medlem tillagd!");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void deleteMember() {
        try {
            System.out.println("\n=== Ta bort medlem ===");

            System.out.print("Ange memberId: ");
            int memberId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Är du säker? (j/n): ");
            String choice = scanner.nextLine().trim();

            if (!choice.equalsIgnoreCase("j")) {
                System.out.println("Borttagning avbruten.");
                return;
            }

            memberService.deleteMember(memberId);

            System.out.println("Medlemmen har tagits bort.");

        } catch (NumberFormatException e) {
            System.out.println("Felaktigt memberId.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

}