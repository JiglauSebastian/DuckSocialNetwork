package domain;

import java.time.LocalDateTime;

public class Friendship extends Entity<Tuple<Long, Long>> {

    private LocalDateTime date;
    private FriendshipStatus status; // Camp nou

    public Friendship(Tuple<Long, Long> id) {
        setId(id); // Setam cheia compusa (ID1, ID2)
        this.date = LocalDateTime.now();
        this.status = FriendshipStatus.PENDING; // Implicit e Pending
    }

    // Constructor complet (folosit la citirea din DB)
    public Friendship(Tuple<Long, Long> id, LocalDateTime date, FriendshipStatus status) {
        setId(id);
        this.date = date;
        this.status = status;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public FriendshipStatus getStatus() {
        return status;
    }

    public void setStatus(FriendshipStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Friendship{" +
                "id=" + getId() +
                ", date=" + date +
                ", status=" + status +
                '}';
    }
}
