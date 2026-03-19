package repository;

import domain.*;
import repository.paging.*;
import repository.paging.Page;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class UserDbRepository implements PagingRepository<Long, User> {

    private Connection connection;
    private UserFactory userFactory = new UserFactory();

    public UserDbRepository(Connection connection) {
        this.connection = connection;
    }

    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String username = rs.getString("username");
        String email = rs.getString("email");
        String password = rs.getString("password");
        String tipUtilizator = rs.getString("tip_utilizator");

        if ("PERSOANA".equalsIgnoreCase(tipUtilizator)) {
            String nume = rs.getString("nume");
            String prenume = rs.getString("prenume");
            String dataNasterii = rs.getString("data_nasterii");
            String ocupatie = rs.getString("ocupatie");
            int empatie = rs.getInt("nivel_empatie");
            User u = userFactory.createPersoana(username, email, password, nume, prenume, dataNasterii, ocupatie, empatie);
            u.setId(id);
            return u;
        } else if ("DUCK".equalsIgnoreCase(tipUtilizator)) {
            String tipRataStr = rs.getString("tip_rata");
            TipRata tipRata = TipRata.valueOf(tipRataStr);
            double viteza = rs.getDouble("viteza");
            double rezistenta = rs.getDouble("rezistenta");
            User u = userFactory.createDuck(username, email, password, tipRata, viteza, rezistenta);
            u.setId(id);
            return u;
        }
        return null;
    }

    @Override
    public User findOne(Long id) {
        String sql = "SELECT u.*, p.nume, p.prenume, p.data_nasterii, p.ocupatie, p.nivel_empatie, " +
                "r.tip_rata, r.viteza, r.rezistenta " +
                "FROM users u " +
                "LEFT JOIN persoane p ON u.id = p.id " +
                "LEFT JOIN rate r ON u.id = r.id " +
                "WHERE u.id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Collection<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT u.*, p.nume, p.prenume, p.data_nasterii, p.ocupatie, p.nivel_empatie, " +
                "r.tip_rata, r.viteza, r.rezistenta " +
                "FROM users u " +
                "LEFT JOIN persoane p ON u.id = p.id " +
                "LEFT JOIN rate r ON u.id = r.id";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User u = extractUserFromResultSet(rs);
                if (u != null) users.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        List<User> users = new ArrayList<>();
        int total = 0;

        String countSql = "SELECT COUNT(*) FROM users";
        try (PreparedStatement psCount = connection.prepareStatement(countSql);
             ResultSet rsCount = psCount.executeQuery()) {
            if (rsCount.next()) {
                total = rsCount.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sql = "SELECT u.*, p.nume, p.prenume, p.data_nasterii, p.ocupatie, p.nivel_empatie, " +
                "r.tip_rata, r.viteza, r.rezistenta " +
                "FROM users u " +
                "LEFT JOIN persoane p ON u.id = p.id " +
                "LEFT JOIN rate r ON u.id = r.id " +
                "LIMIT ? OFFSET ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, pageable.getPageSize());
            ps.setInt(2, pageable.getPageNumber() * pageable.getPageSize());

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User u = extractUserFromResultSet(rs);
                if (u != null) users.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new PageImplementation<>(users, total);
    }

    public Page<Duck> findAllDucksPaged(Pageable pageable, TipRata tipFilter) {
        List<Duck> ducks = new ArrayList<>();
        int total = 0;

        String baseSql = "FROM users u JOIN rate r ON u.id = r.id ";
        String whereClause = (tipFilter != null) ? "WHERE r.tip_rata = ? " : "";

        String countSql = "SELECT COUNT(*) " + baseSql + whereClause;
        try (PreparedStatement psCount = connection.prepareStatement(countSql)) {
            if (tipFilter != null) psCount.setString(1, tipFilter.name());
            ResultSet rsCount = psCount.executeQuery();
            if (rsCount.next()) total = rsCount.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }

        String selectSql = "SELECT u.*, r.tip_rata, r.viteza, r.rezistenta " + baseSql + whereClause + "LIMIT ? OFFSET ?";
        try (PreparedStatement ps = connection.prepareStatement(selectSql)) {
            int paramIndex = 1;
            if (tipFilter != null) ps.setString(paramIndex++, tipFilter.name());
            ps.setInt(paramIndex++, pageable.getPageSize());
            ps.setInt(paramIndex, pageable.getPageNumber() * pageable.getPageSize());

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Long id = rs.getLong("id");
                String username = rs.getString("username");
                String email = rs.getString("email");
                String password = rs.getString("password");
                String tipRataStr = rs.getString("tip_rata");
                double viteza = rs.getDouble("viteza");
                double rezistenta = rs.getDouble("rezistenta");

                Duck d = userFactory.createDuck(username, email, password, TipRata.valueOf(tipRataStr), viteza, rezistenta);
                d.setId(id);
                ducks.add(d);
            }
        } catch (SQLException e) { e.printStackTrace(); }

        return new PageImplementation<>(ducks, total);
    }

    public Page<Persoana> findAllPersonsPaged(Pageable pageable) {
        List<Persoana> persons = new ArrayList<>();
        int total = 0;

        String countSql = "SELECT COUNT(*) FROM users u JOIN persoane p ON u.id = p.id";
        try (PreparedStatement psCount = connection.prepareStatement(countSql);
             ResultSet rsCount = psCount.executeQuery()) {
            if (rsCount.next()) total = rsCount.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }

        String sql = "SELECT u.*, p.nume, p.prenume, p.data_nasterii, p.ocupatie, p.nivel_empatie " +
                "FROM users u " +
                "JOIN persoane p ON u.id = p.id " +
                "LIMIT ? OFFSET ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, pageable.getPageSize());
            ps.setInt(2, pageable.getPageNumber() * pageable.getPageSize());

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Long id = rs.getLong("id");
                String username = rs.getString("username");
                String email = rs.getString("email");
                String password = rs.getString("password");

                String nume = rs.getString("nume");
                String prenume = rs.getString("prenume");
                String dataNasterii = rs.getString("data_nasterii");
                String ocupatie = rs.getString("ocupatie");
                int empatie = rs.getInt("nivel_empatie");

                Persoana p = userFactory.createPersoana(username, email, password, nume, prenume, dataNasterii, ocupatie, empatie);
                p.setId(id);
                persons.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }

        return new PageImplementation<>(persons, total);
    }

    public List<Duck> findAllDucks(TipRata tipFilter) {
        return findAllDucksPaged(new PageableImplementation(0, Integer.MAX_VALUE), tipFilter).getContent().toList();
    }

    @Override
    public User save(User entity) {
        String sqlUser = "INSERT INTO users (username, email, password, tip_utilizator) VALUES (?, ?, ?, ?) RETURNING id";
        try {
            connection.setAutoCommit(false);
            Long generatedId = null;
            try (PreparedStatement psUser = connection.prepareStatement(sqlUser)) {
                psUser.setString(1, entity.getUsername());
                psUser.setString(2, entity.getEmail());
                psUser.setString(3, entity.getPassword());

                String discriminator = (entity instanceof Persoana) ? "PERSOANA" : "DUCK";
                psUser.setString(4, discriminator);

                ResultSet rs = psUser.executeQuery();
                if (rs.next()) {
                    generatedId = rs.getLong(1);
                    entity.setId(generatedId);
                }
            }

            if (generatedId == null) throw new SQLException("Failed to generate ID");

            if (entity instanceof Persoana) {
                Persoana p = (Persoana) entity;
                String sqlPersoana = "INSERT INTO persoane (id, nume, prenume, data_nasterii, ocupatie, nivel_empatie) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement psP = connection.prepareStatement(sqlPersoana)) {
                    psP.setLong(1, generatedId);
                    psP.setString(2, p.getNume());
                    psP.setString(3, p.getPrenume());
                    psP.setString(4, p.getDataNasterii());
                    psP.setString(5, p.getOcupatie());
                    psP.setInt(6, p.getNivelEmpatie());
                    psP.executeUpdate();
                }
            } else if (entity instanceof Duck) {
                Duck d = (Duck) entity;
                String sqlRata = "INSERT INTO rate (id, tip_rata, viteza, rezistenta) VALUES (?, ?, ?, ?)";
                try (PreparedStatement psR = connection.prepareStatement(sqlRata)) {
                    psR.setLong(1, generatedId);
                    psR.setString(2, d.getTip().name());
                    psR.setDouble(3, d.getViteza());
                    psR.setDouble(4, d.getRezistenta());
                    psR.executeUpdate();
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
    public User delete(Long id) {
        User u = findOne(id);
        if (u == null) return null;
        String sql = "DELETE FROM users WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
            return u;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}