package repository;

import domain.Event;
import domain.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class EventDbRepository implements Repository<Long, Event> {
    private Connection connection;

    public EventDbRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Event findOne(Long id) {
        String sql = "SELECT * FROM events WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractEvent(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public Collection<Event> findAll() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY data DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                events.add(extractEvent(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return events;
    }

    private Event extractEvent(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String name = rs.getString("name");
        String description = rs.getString("description");
        Timestamp timestamp = rs.getTimestamp("data");
        String location = rs.getString("location");

        Event e = new Event(name, description, timestamp.toLocalDateTime(), location);
        e.setId(id);
        return e;
    }

    @Override
    public Event save(Event entity) {
        String sql = "INSERT INTO events (name, description, data, location) VALUES (?, ?, ?, ?) RETURNING id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, entity.getName());
            ps.setString(2, entity.getDescription());
            ps.setTimestamp(3, Timestamp.valueOf(entity.getDate()));
            ps.setString(4, entity.getLocation());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                entity.setId(rs.getLong(1));
            } else {
                return entity; // Error
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return entity;
        }
        return null;
    }

    @Override
    public Event delete(Long id) {
        Event e = findOne(id);
        if (e == null) return null;
        String sql = "DELETE FROM events WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) { ex.printStackTrace(); }
        return e;
    }

    // --- METODE SPECIFICE PENTRU SUBSCRIBERS ---

    public void addSubscriber(Long eventId, Long userId) {
        String sql = "INSERT INTO event_subscribers (event_id, user_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void removeSubscriber(Long eventId, Long userId) {
        String sql = "DELETE FROM event_subscribers WHERE event_id = ? AND user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean isSubscribed(Long eventId, Long userId) {
        String sql = "SELECT COUNT(*) FROM event_subscribers WHERE event_id = ? AND user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}