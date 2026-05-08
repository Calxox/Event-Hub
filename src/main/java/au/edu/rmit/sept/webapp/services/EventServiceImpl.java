package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.repositories.EventRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;

@Service
public class EventServiceImpl implements EventService {
    private final EventRepositoryImpl repository;

    @Autowired
    public EventServiceImpl(EventRepositoryImpl repository) {this.repository = repository;}

    @Override
    public Collection<Event> findAll() throws SQLException {
        return repository.findAll();
    }

    @Override
    public Optional<Event> findById(long id) throws SQLException {
        return repository.findById(id);
    }

    @Override
    public Optional<Event> delete(Event event) throws SQLException {
        return repository.deleteEvent(event);
    }

    @Override
    public Optional<Event> create(Event event) throws SQLException {
        return repository.createEvent(event);
    }

    @Override
    public Optional<Event> update(Event event) throws SQLException {
        return repository.updateEvent(event);
    }

    @Override
    public Collection<Event> findByOrganizerId(long organizerId) throws SQLException {
        return repository.findByOrganizerId(organizerId);
    }

}
