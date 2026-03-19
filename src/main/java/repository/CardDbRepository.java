package repository;

import domain.Card;
import domain.Duck;
import domain.SwimmingCard;
import domain.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CardDbRepository implements Repository<Long, Card<?>> {

    private Connection connection;
    private UserDbRepository userRepo; // Il folosim pt a incarca ratele complete

    public CardDbRepository(Connection connection) {
        this.connection = connection;
        this.userRepo = new UserDbRepository(connection);
    }

    private Card<?> extractCard(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nume = rs.getString("nume_card");
        String tip = rs.getString("tip_card");

        Card<Duck> card = new SwimmingCard(nume);
        card.setId(id);

        // Membrii sunt incarcati separat
        loadMembers(card);
        return card;
    }

    private void loadMembers(Card<Duck> card) throws SQLException {
        // SELECT via tabela de legatura card_members
        String sql = "SELECT duck_id FROM card_members WHERE card_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, card.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Long duckId = rs.getLong("duck_id");
                User u = userRepo.findOne(duckId);
                if (u instanceof Duck) {
                    card.getMembri().add((Duck) u);
                    ((Duck) u).setCard(card); // Nota: Duck.card e acum doar o referinta in memorie, in DB e in tabela de legatura
                }
            }
        }
    }

    @Override
    public Card<?> findOne(Long id) {
        String sql = "SELECT * FROM carduri WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return extractCard(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public Collection<Card<?>> findAll() {
        List<Card<?>> carduri = new ArrayList<>();
        String sql = "SELECT * FROM carduri";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) carduri.add(extractCard(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return carduri;
    }

    @Override
    public Card<?> save(Card<?> entity) {
        if (entity.getId() == null) {
            String sql = "INSERT INTO carduri (nume_card, tip_card) VALUES (?, ?) RETURNING id";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, entity.getNumeCard());
                ps.setString(2, "SWIMMING_CARD");

                ResultSet rs = ps.executeQuery();
                if (rs.next()) entity.setId(rs.getLong(1));
            } catch (SQLException e) { e.printStackTrace(); return entity; }
        }

        // Salvarea membrilor in tabela many-to-many
        // Simplificare: stergem asocierile vechi si le punem pe cele curente (sau doar insert ignore)
        // Aici presupunem ca e doar adaugare in acest context demo
        saveMembers(entity);
        return null;
    }

    // Metoda noua pentru a salva relatiile M:N
    public void addMemberToCard(Long cardId, Long duckId) {
        String sql = "INSERT INTO card_members (card_id, duck_id) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, cardId);
            ps.setLong(2, duckId);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Poate exista deja
        }
    }

    private void saveMembers(Card<?> card) {
        for(Object obj : card.getMembri()) {
            Duck d = (Duck) obj;
            addMemberToCard(card.getId(), d.getId());
        }
    }

    @Override
    public Card<?> delete(Long id) {
        Card<?> c = findOne(id);
        if (c == null) return null;
        // ON DELETE CASCADE pe card_members rezolva legaturile
        String sql = "DELETE FROM carduri WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
            return c;
        } catch (SQLException e) { e.printStackTrace(); return null; }
    }
}