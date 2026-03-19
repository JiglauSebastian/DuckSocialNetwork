package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Clasa abstracta User, entitatea de baza din retea[cite: 184].
 * Implementeaza si rolul de 'Observer' (abonat) din Observer Pattern.
 */
public abstract class User extends Entity<Long> {
    private String username;
    private String email;
    private String password;
    private List<String> eventHistory;

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.eventHistory = new ArrayList<>();
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }

    public void login(String password) {
        if (this.password.equals(password)) System.out.println(username + " s-a logat.");
        else System.out.println("Parola gresita.");
    }
    public void logout() { System.out.println(username + " s-a delogat."); }

    public void receiveNotification(String eventName, String message) {
        String notification = "[Notificare pentru " + username + "] " + eventName + ": " + message;
        System.out.println(notification);
        eventHistory.add(notification);
    }

    public List<String> getEventHistory() { return eventHistory; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass().getSuperclass() != o.getClass().getSuperclass()) return false;
        User user = (User) o;
        return Objects.equals(getId(), user.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
