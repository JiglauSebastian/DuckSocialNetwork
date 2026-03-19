package domain;
import java.time.LocalDateTime;

public class RaceEvent extends Event {
    // Constructor adaptat la noua structura Event
    public RaceEvent(String name, String description, LocalDateTime date, String location) {
        super(name, description, date, location);
    }

    // Constructor de compatibilitate (daca e folosit undeva in teste vechi)
    public RaceEvent(String name) {
        super(name, "Fara descriere", LocalDateTime.now(), "Fara locatie");
    }
}