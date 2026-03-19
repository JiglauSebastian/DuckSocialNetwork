/*
package ui;

import domain.*;
import service.*;
import java.util.Scanner;

public class Console {

    private final UserService userService = UserService.getInstance();
    private final FriendshipService friendshipService = FriendshipService.getInstance();
    private final NetworkService networkService = NetworkService.getInstance();
*/
/*    private final EventService eventService = EventService.getInstance();*//*

    private final CardService cardService = CardService.getInstance();

    private final Scanner scanner;

    public Console() {
        this.scanner = new Scanner(System.in);
    }

    private void printMenu() {
        System.out.println("--- Gestiune Utilizatori ---");
        System.out.println("1. Adauga Persoana");
        System.out.println("2. Adauga Rata (Duck)");
        System.out.println("3. Sterge Utilizator");
        System.out.println("--- Gestiune Prietenii ---");
        System.out.println("4. Adauga Prieten");
        System.out.println("5. Sterge Prieten");
        System.out.println("--- Gestiune Carduri & Rate ---");
        System.out.println("6. Creeaza Card (de inotatori)");
        System.out.println("7. Sterge Card");
        System.out.println("8. Adauga Rata in Card");
        System.out.println("9. Vezi Performanta Card");
        System.out.println("--- Evenimente (Observer & Strategy) ---");
        System.out.println("10. Creeaza Cursa (Natatie)");
        System.out.println("11. Sterge Eveniment");
        System.out.println("12. Aboneaza Utilizator la Eveniment");
        System.out.println("13. Ruleaza Cursa (TaskRunner)");
        System.out.println("--- Rapoarte Graf ---");
        System.out.println("14. Afiseaza numarul de comunitati");
        System.out.println("15. Afiseaza cea mai sociabila comunitate");
        System.out.println("--- Jurnalizare ---");
        System.out.println("16. Vezi Jurnal Evenimente Utilizator");
        System.out.println("--- Listare Generala ---");
        System.out.println("17. Afiseaza toti utilizatorii");
        System.out.println("18. Afiseaza toate prieteniile");
        System.out.println("19. Afiseaza toate cardurile");
        System.out.println("20. Afiseaza toate evenimentele");

        System.out.println("0. Iesire");
    }

    public void run() {
        while (true) {
            printMenu();
            System.out.print(">> Alege optiunea: ");
            String opt = scanner.nextLine();
            try {
                switch (opt) {
                    case "1": uiAddPersoana(); break;
                    case "2": uiAddDuck(); break;
                    case "3": uiRemoveUser(); break;
                    case "4": uiAddFriend(); break;
                    case "5": uiRemoveFriend(); break;
                    case "6": uiCreateCard(); break;
                    case "7": uiRemoveCard(); break;
                    case "8": uiAddDuckToCard(); break;
                    case "9": uiShowCardPerf(); break;
*/
/*                    case "10": uiCreateRace(); break;
                    case "11": uiRemoveEvent(); break;
                    case "12": uiSubscribe(); break;
                    case "13": uiRunRace(); break;*//*

                    case "14": uiShowNrCommunities(); break;
                    case "15": uiShowMostSociable(); break;
                    case "16": uiShowEventHistory(); break;
                    case "17": uiShowAllUsers(); break;
                    case "18": uiShowAllFriendships(); break;
                    case "19": uiShowAllCards(); break;
*/
/*                    case "20": uiShowAllEvents(); break;*//*



                    case "0": System.out.println("La revedere!"); return;
                    default: System.out.println("Optiune invalida. Incearca din nou.");
                }
            } catch (RuntimeException e) {
                System.out.println("--- EROARE ---");
                System.out.println(e.getMessage());
                System.out.println("--------------");
            } catch (Exception e) {
                System.out.println("Eroare neasteptata: " + e.getMessage());
            }
        }
    }

    // --- METODE UI ---

    private void uiAddPersoana() {
        System.out.println("--- Adaugare Persoana ---");
        System.out.print("Username: "); String user = scanner.nextLine();
        System.out.print("Email: "); String email = scanner.nextLine();
        System.out.print("Parola: "); String pass = scanner.nextLine();
        System.out.print("Nume: "); String nume = scanner.nextLine();
        System.out.print("Prenume: "); String prenume = scanner.nextLine();
        System.out.print("Data Nasterii (YYYY-MM-DD): "); String dataNasterii = scanner.nextLine();
        System.out.print("Ocupatie: "); String ocupatie = scanner.nextLine();
        System.out.print("Nivel Empatie (1-10): ");
        int empatie = Integer.parseInt(scanner.nextLine());

        userService.addPersoana(user, email, pass, nume, prenume, dataNasterii, ocupatie, empatie);
        System.out.println("Persoana a fost adaugata!");
    }

    private void uiAddDuck() {
        System.out.println("--- Adaugare Rata ---");
        System.out.print("Username: "); String user = scanner.nextLine();
        System.out.print("Email: "); String email = scanner.nextLine();
        System.out.print("Parola: "); String pass = scanner.nextLine();
        System.out.print("Tip (SWIMMING, FLYING, FLYING_AND_SWIMMING): ");
        TipRata tip = TipRata.valueOf(scanner.nextLine().toUpperCase());
        System.out.print("Viteza: "); double viteza = Double.parseDouble(scanner.nextLine());
        System.out.print("Rezistenta: "); double rez = Double.parseDouble(scanner.nextLine());

        userService.addDuck(user, email, pass, tip, viteza, rez);
        System.out.println("Rata a fost adaugata!");
    }

    private void uiRemoveUser() {
        System.out.print("ID utilizator de sters: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            userService.removeUser(id);
            System.out.println("Utilizator sters!");
        } catch (NumberFormatException e) {
            System.out.println("ID invalid!");
        }
    }

    private void uiAddFriend() {
        System.out.print("ID Utilizator 1: "); Long id1 = Long.parseLong(scanner.nextLine());
        System.out.print("ID Utilizator 2: "); Long id2 = Long.parseLong(scanner.nextLine());
        friendshipService.addFriend(id1, id2);
        System.out.println("Prietenie creata!");
    }

    private void uiRemoveFriend() {
        System.out.print("ID Utilizator 1: "); Long id1 = Long.parseLong(scanner.nextLine());
        System.out.print("ID Utilizator 2: "); Long id2 = Long.parseLong(scanner.nextLine());
        friendshipService.removeFriend(id1, id2);
        System.out.println("Prietenie stearsa!");
    }

    private void uiCreateCard() {
        System.out.print("Nume Card (de inotatori): "); String nume = scanner.nextLine();
        cardService.createSwimmingCard(nume);
        System.out.println("Card creat!");
    }

    private void uiRemoveCard() {
        System.out.println("--- Stergere Card ---");
        System.out.print("ID Card de sters: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            cardService.removeCard(id);
            System.out.println("Cardul a fost sters! (Membrii au fost decuplati)");
        } catch (NumberFormatException e) {
            System.out.println("ID invalid!");
        }
    }

   */
/*private void uiRemoveEvent() {
        System.out.println("--- Stergere Eveniment ---");
        System.out.print("ID Eveniment de sters: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            eventService.removeEvent(id);
            System.out.println("Evenimentul a fost sters!");
        } catch (NumberFormatException e) {
            System.out.println("ID invalid!");
        }
    }*//*


    private void uiAddDuckToCard() {
        System.out.print("ID Rata: "); Long duckId = Long.parseLong(scanner.nextLine());
        System.out.print("ID Card: "); Long cardId = Long.parseLong(scanner.nextLine());
        cardService.addDuckToCard(duckId, cardId);
        System.out.println("Rata a fost adaugata in card!");
    }

    private void uiShowCardPerf() {
        System.out.print("ID Card: "); Long cardId = Long.parseLong(scanner.nextLine());
        cardService.showCardPerformance(cardId);
    }

*/
/*    private void uiCreateRace() {
        System.out.print("Numele cursei: "); String nume = scanner.nextLine();
        System.out.print("Cate culoare (M): ");
        int m = Integer.parseInt(scanner.nextLine());
        Culoar[] culoare = new Culoar[m];
        System.out.println("Introduceti distantele:");
        for (int i = 0; i < m; i++) {
            System.out.print("Distanta Culoar " + (i + 1) + ": ");
            double dist = Double.parseDouble(scanner.nextLine());
            culoare[i] = new Culoar(i + 1, dist);
        }
        eventService.createRaceEvent(nume, culoare);
        System.out.println("Cursa creata in DB!");
    }

    private void uiSubscribe() {
        System.out.print("ID Utilizator: "); Long userId = Long.parseLong(scanner.nextLine());
        System.out.print("ID Eveniment: "); Long eventId = Long.parseLong(scanner.nextLine());
        eventService.subscribeUserToEvent(userId, eventId);
    }

    private void uiRunRace() {
        System.out.print("ID-ul cursei de rulat: ");
        Long id = Long.parseLong(scanner.nextLine());
        eventService.runEvent(id);
    }*//*


    private void uiShowNrCommunities() {
        System.out.println("Numar total de comunitati: " + networkService.getNumberOfCommunities());
    }

    private void uiShowMostSociable() {
        System.out.println("Cea mai sociabila comunitate:");
        var com = networkService.getMostSociableCommunity();
        if (com.isEmpty()) System.out.println("Nicio comunitate.");
        else com.forEach(System.out::println);
    }

    private void uiShowEventHistory() {
        System.out.print("ID Utilizator: "); Long id = Long.parseLong(scanner.nextLine());
        userService.showEventHistory(id);
    }

    private void uiShowAllUsers() {
        System.out.println("--- Utilizatori ---");
        userService.getAllUsers().forEach(System.out::println);
    }

    private void uiShowAllFriendships() {
        System.out.println("--- Prietenii ---");
        friendshipService.getAllFriendships().forEach(f ->
                System.out.println(f.getIdUser1() + " <-> " + f.getIdUser2())
        );
    }

    private void uiShowAllCards() {
        System.out.println("--- Carduri ---");
        cardService.getAllCards().forEach(System.out::println);
    }

*/
/*    private void uiShowAllEvents() {
        System.out.println("--- Evenimente ---");
        eventService.getAllEvents().forEach(System.out::println);
    }*//*

}
*/
