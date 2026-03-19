package repository;

import domain.Friendship;
import domain.FriendshipStatus;
import domain.Tuple;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Collection; // Import important
import java.util.HashSet;
import java.util.Set;

public class FriendshipDbRepository implements Repository<Tuple<Long, Long>, Friendship> {
    private Connection connection;

    public FriendshipDbRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Friendship findOne(Tuple<Long, Long> id) {
        String sql = "SELECT * FROM friendships WHERE user1_id = ? AND user2_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id.getLeft());
            ps.setLong(2, id.getRight());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Timestamp date = rs.getTimestamp("friends_from");
                String statusStr = rs.getString("status");
                FriendshipStatus status = FriendshipStatus.valueOf(statusStr);

                return new Friendship(id, date.toLocalDateTime(), status);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // --- CORECTIE AICI: Returnam Collection, nu Iterable ---
    @Override
    public Collection<Friendship> findAll() {
        Set<Friendship> friendships = new HashSet<>();
        String sql = "SELECT * FROM friendships";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Long u1 = rs.getLong("user1_id");
                Long u2 = rs.getLong("user2_id");
                Timestamp date = rs.getTimestamp("friends_from");
                String statusStr = rs.getString("status");

                // Gestionam cazul in care statusul e null in DB (pentru date vechi)
                FriendshipStatus status = (statusStr != null) ? FriendshipStatus.valueOf(statusStr) : FriendshipStatus.PENDING;

                Friendship f = new Friendship(new Tuple<>(u1, u2), date.toLocalDateTime(), status);
                friendships.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return friendships;
    }

    @Override
    public Friendship save(Friendship entity) {
        String sql = "INSERT INTO friendships (user1_id, user2_id, friends_from, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, entity.getId().getLeft());
            ps.setLong(2, entity.getId().getRight());
            ps.setTimestamp(3, Timestamp.valueOf(entity.getDate()));
            ps.setString(4, entity.getStatus().name());

            ps.executeUpdate();
            return null;
        } catch (SQLException e) {
            return entity;
        }
    }

    @Override
    public Friendship delete(Tuple<Long, Long> id) {
        Friendship f = findOne(id);
        if (f == null) return null;

        String sql = "DELETE FROM friendships WHERE user1_id = ? AND user2_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id.getLeft());
            ps.setLong(2, id.getRight());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return f;
    }

    // Metoda specifica pentru Update Status
    public void updateFriendship(Friendship friendship) {
        String sql = "UPDATE friendships SET status = ? WHERE user1_id = ? AND user2_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, friendship.getStatus().name());
            ps.setLong(2, friendship.getId().getLeft());
            ps.setLong(3, friendship.getId().getRight());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}