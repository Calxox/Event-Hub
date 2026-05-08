package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Feedback;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

@Repository
public class FeedbackRepositoryImpl implements FeedbackRepository {

    private final DataSource dataSource;

    public FeedbackRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Feedback map(ResultSet rs) throws SQLException {
        return new Feedback(
                rs.getLong("ID"),
                rs.getLong("EVENTID"),
                rs.getLong("USERID"),
                rs.getString("NAME"),
                rs.getString("MESSAGE"),
                rs.getTimestamp("CREATED_AT").toLocalDateTime()
        );
    }

    @Override
    public Collection<Feedback> findAll() throws SQLException {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM FEEDBACK ORDER BY CREATED_AT DESC");
             ResultSet rs = ps.executeQuery()) {

            Collection<Feedback> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    @Override
    public Collection<Feedback> findByEventId(long eventId) throws SQLException {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM FEEDBACK WHERE EVENTID = ? ORDER BY CREATED_AT DESC")) {

            ps.setLong(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                Collection<Feedback> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    @Override
    public Optional<Feedback> findById(long id) throws SQLException {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM FEEDBACK WHERE ID = ?")) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        }
    }

    @Override
    public Optional<Feedback> create(Feedback feedback) throws SQLException {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO FEEDBACK (EVENTID, USERID, NAME, MESSAGE) VALUES (?, ?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, feedback.eventId());
            ps.setLong(2, feedback.userId());
            ps.setString(3, feedback.name());
            ps.setString(4, feedback.message());

            int affected = ps.executeUpdate();
            if (affected == 0) return Optional.empty();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return findById(keys.getLong(1));
            }
            return Optional.empty();
        }
    }

    @Override
    public Optional<Feedback> update(Feedback feedback) throws SQLException {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE FEEDBACK SET EVENTID = ?, USERID = ?, NAME = ?, MESSAGE = ? WHERE ID = ?")) {

            ps.setLong(1, feedback.eventId());
            ps.setLong(2, feedback.userId());
            ps.setString(3, feedback.name());
            ps.setString(4, feedback.message());
            ps.setLong(5, feedback.id());

            int affected = ps.executeUpdate();
            if (affected == 0) return Optional.empty();
            return findById(feedback.id());
        }
    }

    @Override
    public boolean delete(long id) throws SQLException {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM FEEDBACK WHERE ID = ?")) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
