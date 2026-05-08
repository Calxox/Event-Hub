package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Feedback;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;

public interface FeedbackService {
    Collection<Feedback> listAll() throws SQLException;
    Collection<Feedback> listByEvent(long eventId) throws SQLException;
    Optional<Feedback> get(long id) throws SQLException;

    Optional<Feedback> create(long eventId, long userId, String name, String message) throws SQLException;
    Optional<Feedback> update(Feedback feedback) throws SQLException; // uses feedback.id()
    boolean delete(long id) throws SQLException;
}
