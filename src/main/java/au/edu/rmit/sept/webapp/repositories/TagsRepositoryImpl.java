package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Tags;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class TagsRepositoryImpl implements TagsRepository {

    private final JdbcTemplate jdbcTemplate;

    public TagsRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Tags save(Tags tag) {
        final String normalized = tag.tagName() == null ? "" : tag.tagName().trim().toLowerCase();
        if (normalized.isEmpty()) {
            return tag;
        }
        jdbcTemplate.update(
                "MERGE INTO TAGS_MASTER (TAG_NAME) KEY(TAG_NAME) VALUES (?)",
                normalized
        );

        Long tagId = jdbcTemplate.queryForObject(
                "SELECT ID FROM TAGS_MASTER WHERE TAG_NAME = ?",
                new Object[]{normalized},
                Long.class
        );

        jdbcTemplate.update(
                "MERGE INTO EVENT_TAGS (EVENT_ID, TAG_ID) KEY(EVENT_ID, TAG_ID) VALUES (?, ?)",
                tag.eventId(), tagId
        );

        return new Tags(tagId, tag.eventId(), normalized);
    }

    @Override
    public List<Tags> findByEventId(long eventId) {
        return jdbcTemplate.query(
                "SELECT m.ID as TAG_ID, et.EVENT_ID, m.TAG_NAME " +
                        "FROM EVENT_TAGS et " +
                        "JOIN TAGS_MASTER m ON et.TAG_ID = m.ID " +
                        "WHERE et.EVENT_ID = ?",
                new Object[]{eventId},
                (rs, rowNum) -> new Tags(
                        rs.getLong("TAG_ID"),
                        rs.getLong("EVENT_ID"),
                        rs.getString("TAG_NAME")
                )
        );
    }

    @Override
    public void deleteByEventId(long eventId) {
        jdbcTemplate.update("DELETE FROM EVENT_TAGS WHERE EVENT_ID = ?", eventId);
    }

    @Override
    public List<String> findAllTagNames() {
        return jdbcTemplate.query(
                "SELECT TAG_NAME FROM TAGS_MASTER ORDER BY TAG_NAME",
                (rs, rowNum) -> rs.getString("TAG_NAME")
        );
    }
}
