package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.RSVPs;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;

public interface RSVPRepository {


    /*
     * @params
     * @returns: all users in RSVPs table
     */
    Collection<RSVPs> findAll() throws SQLException;

    Collection<RSVPs> findByUserId(long userId) throws SQLException;

    Collection<RSVPs> findByEventId(long eventId) throws SQLException;

    boolean existsRSVP(long eventId, long userId) throws SQLException;

    Optional<RSVPs> findById(long id) throws SQLException;

    RSVPs save(RSVPs rsvp) throws SQLException;

    Optional<RSVPs> update(RSVPs rsvp) throws SQLException;

    void deleteById(RSVPs rsvp) throws SQLException;
}
