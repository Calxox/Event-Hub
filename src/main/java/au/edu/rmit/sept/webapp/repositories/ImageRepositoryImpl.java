package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.ImageData;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.List;
import java.util.Optional;

@Repository
public class ImageRepositoryImpl implements ImageRepository {

    private final JdbcTemplate jdbcTemplate;

    public ImageRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int save(String name, byte[] data, Long eventId) {
        String sql = "INSERT INTO images (name, data, event_id) VALUES (?, ?, ?)";
        return jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setBytes(2, data);
            ps.setLong(3, eventId);
            return ps;
        });
    }

    @Override
    public Optional<ImageData> findById(Long id) {
        String sql = "SELECT * FROM images WHERE id = ?";
        return jdbcTemplate.query(sql, new Object[]{id}, imageRowMapper())
                .stream().findFirst();
    }

    @Override
    public List<ImageData> findByEventId(Long eventId) {
        String sql = "SELECT * FROM images WHERE event_id = ?";
        return jdbcTemplate.query(sql, new Object[]{eventId}, imageRowMapper());
    }

    private RowMapper<ImageData> imageRowMapper() {
        return (rs, rowNum) -> new ImageData(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getBytes("data"),
                rs.getLong("event_id")
        );
    }
    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM images WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
    @Override
    public void deleteByEventId(Long eventId) {
        String sql = "DELETE FROM images WHERE event_id = ?";
        jdbcTemplate.update(sql, eventId);
    }

}