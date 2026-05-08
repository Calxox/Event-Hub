package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Event;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

@Repository
public class EventRepositoryImpl implements  EventRepository {
    private final DataSource dataSource;

    public EventRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Event ExtractEvent(ResultSet rs) throws SQLException { //used to extract the event from the result set

        return new Event(rs.getLong(1), rs.getString(2), rs.getLong(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getTime(7), rs.getDate(8), rs.getDate(9));
    }

    /*
     * @params N/A
     * @returns Collection<Event> events
     * returns all the events in the database
     */

    @Override
    public Collection<Event> findAll() throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            PreparedStatement stm = connection.prepareStatement(
                    "SELECT * FROM EVENTS"
            );

            ResultSet rs =  stm.executeQuery();
            Collection<Event> events = new ArrayList<>();
            while(rs.next()) {
                events.add(ExtractEvent(rs));
            }
            return events;
        }catch (SQLException e){
            throw new SQLException(e.getMessage());
        }
    }

    /*
     * @params long id
     * @returns Optional<Event>
     * returns event by id
     */
    @Override
    public Optional<Event> findById(long id) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            PreparedStatement stm = connection.prepareStatement(
                    "SELECT * FROM EVENTS WHERE id = ?"
            );
            stm.setLong(1, id);
            ResultSet rs =  stm.executeQuery();
            if(rs.next()) {
                return Optional.of(ExtractEvent(rs));
            }
            return Optional.empty();
        }catch (SQLException e){
            throw new SQLException("Error while executing findById(id)");
        }
    }

    /*
     * @params Optional<Event
     * @returns Optional<Event>
     * deletes event by id in the database
     */
    @Override
    public Optional<Event> deleteEvent(Event event) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            PreparedStatement stm = connection.prepareStatement(
                    "DELETE FROM EVENTS WHERE id = ?"
            );
            stm.setLong(1, event.id());
            int rowsAffected = stm.executeUpdate();
            if(rowsAffected != 0){
                return Optional.of(event);
            }
            return Optional.empty();
        }
    }

    /*
     * @params Event event
     * @return Optional<Event>
     * Inserts into EVENTS with the event in params
     */
    @Override
    public Optional<Event> createEvent(Event event) throws SQLException {
        String insertSql = "INSERT INTO EVENTS (organizer, organizerId, eventName, eventDescription, eventLocation, timeStarting, dateStarting) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String selectSql = "SELECT ID, organizer, organizerId, eventName, eventDescription, eventLocation, timeStarting, dateStarting, dateCreated " +
                "FROM EVENTS WHERE organizer = ? AND organizerId = ? AND eventName = ? AND dateStarting = ? AND timeStarting = ? ORDER BY ID DESC LIMIT 1";

        try (Connection connection = this.dataSource.getConnection();
             PreparedStatement insertStm = connection.prepareStatement(insertSql)) {

            insertStm.setString(1, event.organizer());
            insertStm.setLong(2, event.organizerId());
            insertStm.setString(3, event.eventName());
            insertStm.setString(4, event.eventDescription());
            insertStm.setString(5, event.eventLocation());
            insertStm.setTime(6, event.timeStarting());
            insertStm.setDate(7, event.dateStarting());

            int rowsAffected = insertStm.executeUpdate();
            if (rowsAffected == 0) {
                return Optional.empty();
            }

            // Now select the row we just inserted to obtain its ID.
            try (PreparedStatement selectStm = connection.prepareStatement(selectSql)) {
                selectStm.setString(1, event.organizer());
                selectStm.setLong(2, event.organizerId());
                selectStm.setString(3, event.eventName());
                selectStm.setDate(4, event.dateStarting());
                selectStm.setTime(5, event.timeStarting());

                try (ResultSet rs = selectStm.executeQuery()) {
                    if (rs.next()) {
                        Event created = new Event(
                                rs.getLong("ID"),
                                rs.getString("organizer"),
                                rs.getLong("organizerId"),
                                rs.getString("eventName"),
                                rs.getString("eventDescription"),
                                rs.getString("eventLocation"),
                                rs.getTime("timeStarting"),
                                rs.getDate("dateStarting"),
                                rs.getDate("dateCreated")
                        );
                        return Optional.of(created);
                    } else {
                        return Optional.empty();
                    }
                }
            }

        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    /*
     * @params Event event
     * @return Optional<Event> event
     * Updates the event inside the database
     */
    @Override
    public Optional<Event> updateEvent(Event event) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
           PreparedStatement stm = connection.prepareStatement(
                   "UPDATE EVENTS SET organizer=?, organizerId=?, eventName=?, eventDescription=?, eventLocation=?, timeStarting=?, dateStarting=? WHERE id = ?"
           );

           stm.setString(1, event.organizer());
           stm.setLong(2, event.organizerId());
           stm.setString(3, event.eventName());
           stm.setString(4, event.eventDescription());
          stm.setString(5, event.eventLocation());
          stm.setTime(6, event.timeStarting());
           stm.setDate(7, event.dateStarting());
           stm.setLong(8, event.id());

           int rowsAffected = stm.executeUpdate();
           if(rowsAffected == 0) throw new SQLException("Error Executing updateEvent(event): User Doesnt Exist");
           return Optional.of(event);
        } catch (SQLException e) {
            throw new SQLException(e);
        }
    }
    @Override
    public Collection<Event> findByOrganizerId(long organizerId) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()) {
            PreparedStatement stm = connection.prepareStatement(
                    "SELECT * FROM EVENTS WHERE organizerId = ?"
            );
            stm.setLong(1, organizerId);
            ResultSet rs = stm.executeQuery();

            Collection<Event> events = new ArrayList<>();
            while (rs.next()) {
                events.add(ExtractEvent(rs));
            }
            return events;
        } catch (SQLException e) {
            throw new SQLException("Error executing findByOrganizerId: " + e.getMessage());
        }
    }

}
