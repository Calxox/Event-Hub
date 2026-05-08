package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Feedback;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;

/**
 * Repository interface for CRUD operations on the FEEDBACK table.
 */
public interface FeedbackRepository {

    // Retrieve all feedback (latest first)
    Collection<Feedback> findAll() throws SQLException;

    // Retrieve all feedback for a specific event
    Collection<Feedback> findByEventId(long eventId) throws SQLException;

    // Find one feedback by ID
    Optional<Feedback> findById(long id) throws SQLException;

    // Insert a new feedback entry
    Optional<Feedback> create(Feedback feedback) throws SQLException;

    // Update an existing feedback entry
    Optional<Feedback> update(Feedback feedback) throws SQLException;

    // Delete feedback by ID
    boolean delete(long id) throws SQLException;
}
