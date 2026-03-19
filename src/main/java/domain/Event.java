package domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Clasa Event adaptata pentru DB si Observer Pattern.
 */
public class Event extends Entity<Long> { // 1. Am scos "abstract"
    private String name;

    // 2. Campuri noi necesare pentru Baza de Date
    private String description;
    private LocalDateTime date;
    private String location;

    // Lista de abonati (pentru Observer in memorie)
    private List<User> subscribers;

    // 3. Constructor complet
    public Event(String name, String description, LocalDateTime date, String location) {
        this.name = name;
        this.description = description;
        this.date = date;
        this.location = location;
        this.subscribers = new ArrayList<>();
    }

    // --- Observer Pattern Methods (Pastrate din codul tau) ---
    public void subscribe(User user) {
        if (!subscribers.contains(user)) {
            subscribers.add(user);
        }
    }

    public void unsubscribe(User user) {
        subscribers.remove(user);
    }

    public void notifySubscribers(String message) {
        for (User user : subscribers) {
            // Presupunem ca User are metoda receiveNotification
            // Daca nu o are, o vom adauga in User.java
            user.receiveNotification(this.name, message);
        }
    }

    // --- Getters & Setters ---

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public List<User> getSubscribers() { return subscribers; }
    public void setSubscribers(List<User> subscribers) { this.subscribers = subscribers; }

    @Override
    public String toString() {
        return name + " (" + date.toString().replace("T", " ") + ") @ " + location;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Event event = (Event) o;
        return Objects.equals(name, event.name) &&
                Objects.equals(date, event.date) &&
                Objects.equals(location, event.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, date, location);
    }
}