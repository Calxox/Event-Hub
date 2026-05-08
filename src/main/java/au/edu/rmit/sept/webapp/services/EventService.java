package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Event;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;

public interface EventService {
    Collection<Event> findAll() throws SQLException;
    Optional<Event> findById(long organizerId) throws SQLException;

    Optional<Event> delete(Event event) throws SQLException;
    Optional<Event> create(Event event) throws SQLException;
    Optional<Event> update(Event event) throws SQLException;

    Collection<Event> findByOrganizerId(long organizerId) throws SQLException;

}
