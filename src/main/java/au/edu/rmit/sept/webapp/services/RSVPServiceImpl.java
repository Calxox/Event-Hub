package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.RSVPs;
import au.edu.rmit.sept.webapp.repositories.RSVPRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;

@Service
public class RSVPServiceImpl implements RSVPService {

    private final RSVPRepository repository;
    @Autowired
    public RSVPServiceImpl(RSVPRepository repository) {
        this.repository = repository;
    }

    @Override
    public Collection<RSVPs> findAll() throws SQLException {
        return repository.findAll();
    }

    @Override
    public Collection<RSVPs> findByUserId(long userId) throws SQLException {
        return repository.findByUserId(userId);
    }

    @Override
    public Collection<RSVPs> findByEventId(long eventId) throws SQLException {
        return repository.findByEventId(eventId);
    }

    @Override
    public boolean existRSVP(long eventId, long userId) throws SQLException {
        return repository.existsRSVP(eventId, userId);
    }

    @Override
    public Optional<RSVPs> findById(long id) throws SQLException {
        return repository.findById(id);
    }

    @Override
    public RSVPs save(RSVPs rsvp) throws SQLException {
        return repository.save(rsvp);
    }

    @Override
    public Optional<RSVPs> update(RSVPs rsvp) throws SQLException {
        return repository.update(rsvp);
    }

    @Override
    public void delete(RSVPs rsvp) throws SQLException {
        repository.deleteById(rsvp);
    }
}
