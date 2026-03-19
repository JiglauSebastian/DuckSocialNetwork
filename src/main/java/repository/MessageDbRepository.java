package repository;

import domain.Message;
import domain.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection; // Import corect
import java.util.List;

public class MessageDbRepository implements Repository<Long, Message> {
    private Connection connection;
    private UserDbRepository userRepo;

    public MessageDbRepository(Connection connection, UserDbRepository userRepo) {
        this.connection = connection;
        this.userRepo = userRepo;
    }

    @Override
    public Message findOne(Long id) {
        String sql = "SELECT * FROM messages WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractMessage(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // --- CORECTIA ESTE AICI: Returnam Collection, nu Iterable ---
    @Override
    public Collection<Message> findAll() {
        java.util.List<Message> messages = new java.util.ArrayList<>();
        String sql = "SELECT * FROM messages ORDER BY data ASC";
        try (java.sql.PreparedStatement ps = connection.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                messages.add(extractMessage(rs));
            }
        } catch (java.sql.SQLException e) { e.printStackTrace(); }
        return messages;
    }

    private Message extractMessage(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long fromId = rs.getLong("from_user_id");
        String text = rs.getString("message_text");
        Timestamp timestamp = rs.getTimestamp("data");
        Long replyId = rs.getObject("reply_to_id") != null ? rs.getLong("reply_to_id") : null;

        User from = userRepo.findOne(fromId);
        List<User> to = loadRecipients(id);

        Message msg = new Message(from, to, text);
        msg.setId(id);
        msg.setData(timestamp.toLocalDateTime());

        if (replyId != null) {
            Message replyMsg = findOneSimple(replyId);
            msg.setReply(replyMsg);
        }

        return msg;
    }

    private Message findOneSimple(Long id) {
        String sql = "SELECT * FROM messages WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Long fromId = rs.getLong("from_user_id");
                String text = rs.getString("message_text");
                Timestamp timestamp = rs.getTimestamp("data");
                User from = userRepo.findOne(fromId);
                List<User> to = loadRecipients(id);
                Message m = new Message(from, to, text);
                m.setId(id);
                m.setData(timestamp.toLocalDateTime());
                return m;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private List<User> loadRecipients(Long msgId) {
        List<User> recipients = new ArrayList<>();
        String sql = "SELECT to_user_id FROM message_recipients WHERE message_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, msgId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                recipients.add(userRepo.findOne(rs.getLong("to_user_id")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return recipients;
    }

    @Override
    public Message save(Message entity) {
        String sql = "INSERT INTO messages (from_user_id, message_text, data, reply_to_id) VALUES (?, ?, ?, ?) RETURNING id";

        try {
            connection.setAutoCommit(false);

            Long msgId = null;
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setLong(1, entity.getFrom().getId());
                ps.setString(2, entity.getMessage());
                ps.setTimestamp(3, Timestamp.valueOf(entity.getData()));

                if (entity.getReply() != null) {
                    ps.setLong(4, entity.getReply().getId());
                } else {
                    ps.setNull(4, Types.BIGINT);
                }

                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    msgId = rs.getLong(1);
                    entity.setId(msgId);
                }
            }

            if (msgId != null && entity.getTo() != null) {
                String sqlRecipients = "INSERT INTO message_recipients (message_id, to_user_id) VALUES (?, ?)";
                try (PreparedStatement psR = connection.prepareStatement(sqlRecipients)) {
                    for (User recipient : entity.getTo()) {
                        psR.setLong(1, msgId);
                        psR.setLong(2, recipient.getId());
                        psR.executeUpdate();
                    }
                }
            }

            connection.commit();
            return null;
        } catch (SQLException e) {
            try { connection.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return entity;
        } finally {
            try { connection.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    @Override
    public Message delete(Long id) {
        Message m = findOne(id);
        if(m == null) return null;
        String sql = "DELETE FROM messages WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        return m;
    }
}