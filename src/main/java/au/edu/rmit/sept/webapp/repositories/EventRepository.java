package au.edu.rmit.sept.webapp.repositories;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;
import au.edu.rmit.sept.webapp.models.Event;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository {

    Collection<Event> findAll() throws SQLException;
    Optional<Event> findById(long id) throws SQLException;

    Optional<Event> deleteEvent(Event event) throws SQLException;

    Optional<Event> createEvent(Event event) throws SQLException;

    Optional<Event> updateEvent(Event event) throws SQLException;

    Collection<Event> findByOrganizerId(long organizerId) throws SQLException;


}
