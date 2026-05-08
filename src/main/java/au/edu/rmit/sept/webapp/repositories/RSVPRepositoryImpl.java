package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.RSVPs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

@Repository
public class RSVPRepositoryImpl implements RSVPRepository {
    private final DataSource dataSource;

    @Autowired
    public RSVPRepositoryImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private RSVPs ExtractRSVP(ResultSet rs) throws SQLException {
        return new RSVPs(rs.getLong(1), rs.getLong(2), rs.getLong(3));
    }

    /*
     * @params
     * @returns: all users in RSVPs table
     */
    @Override
    public Collection<RSVPs> findAll() throws SQLException {
        try(Connection connection = this.dataSource.getConnection()){

            PreparedStatement statement = connection.prepareStatement(
                    "SELECT * FROM RSVPs"
            );

            ResultSet resultSet = statement.executeQuery();

            Collection<RSVPs> rsvps = new ArrayList<>();
            while (resultSet.next()) {
                rsvps.add(ExtractRSVP(resultSet));
            }

            return rsvps;
        }catch (SQLException e){
            throw new SQLException("Error while executing findAll()", e);
        }
    }
    /*
     * @params long userId
     * @return RSVP of USER
     * returns the all user's rsvp's
     */
    @Override
    public Collection<RSVPs> findByUserId(long userId) throws SQLException {
        try(Connection connection = this.dataSource.getConnection()){

            PreparedStatement stm =  connection.prepareStatement(
                    "SELECT * FROM RSVPs WHERE userId = ?"
            );

            stm.setLong(1, userId);

            ResultSet resultSet = stm.executeQuery();

            Collection<RSVPs> rsvps = new ArrayList<>();

            while (resultSet.next()) {
                rsvps.add(ExtractRSVP(resultSet));
            }

            return rsvps;
        }catch (SQLException e){
            throw new SQLException("Error while executing findByUserId()", e);
        }
    }
    /*
     * @params eventId
     * @return RSVP rsvp
     * returns all rsvp's by eventId
     */
    @Override
    public Collection<RSVPs> findByEventId(long eventId) throws SQLException {
        try(Connection connection = this.dataSource.getConnection()){

            PreparedStatement stm = connection.prepareStatement(
                    "SELECT * FROM RSVPs WHERE eventId = ?"
            );

            stm.setLong(1, eventId);

            ResultSet resultSet = stm.executeQuery();

            Collection<RSVPs> rsvps = new ArrayList<>();
            while (resultSet.next()) {
                rsvps.add(ExtractRSVP(resultSet));
            }

            return rsvps;
        } catch (SQLException e){
            throw new SQLException("Error while executing findByEventId()", e);
        }
    }

    /*
     * @params long eventId, long userId
     * @return boolean
     * returns if the RSVP exist in the database
     */
    @Override
    public boolean existsRSVP(long eventId, long userId) throws SQLException {
        try(Connection connection = this.dataSource.getConnection()){

            PreparedStatement stm = connection.prepareStatement(
                    "SELECT * FROM RSVPs WHERE eventId = ? AND userId = ?"
            );
            stm.setLong(1, eventId);
            stm.setLong(2, userId);

            ResultSet resultSet = stm.executeQuery();
            return resultSet.next();
        } catch (SQLException e){
            throw new SQLException("Error while executing existsRSVP()", e);
        }
    }

    /*
     * @param long id
     * @return RSVP
     * returns the RSVP corresponding id
     */
    @Override
    public Optional<RSVPs> findById(long id) throws SQLException {
        try(Connection connection = this.dataSource.getConnection()){

            PreparedStatement stm = connection.prepareStatement(
                    "SELECT * FROM RSVPs WHERE id = ?"
            );

            stm.setLong(1, id);
            ResultSet resultSet = stm.executeQuery();

            if (resultSet.next()) {
                return Optional.of(ExtractRSVP(resultSet));
            }
            return Optional.empty();
        } catch (SQLException e){
            throw new SQLException("Error while executing findById()", e);
        }
    }
    /*
     * @params RSVP rsvp
     * @returns RSVP rsvp
     * Inserts into the database that the user rsvp'd
     */
    @Override
    public RSVPs save(RSVPs rsvp) throws SQLException {
        try(Connection connection = this.dataSource.getConnection()){

            PreparedStatement stm = connection.prepareStatement(
                    "INSERT INTO RSVPs (eventId, userId) VALUES(?, ?)"
            );

            stm.setLong(1, rsvp.eventId());
            stm.setLong(2, rsvp.userId());

            stm.executeUpdate();

            return rsvp;
        } catch (SQLException e){
            throw new SQLException("Error while executing save(RSVPs)", e);
        }
    }
    /*
     * @params RSVP rsvp
     * @returns Optional<RSVPs>
     * updates the RSVP by id
     */

    @Override
    public Optional<RSVPs> update(RSVPs rsvp) throws SQLException {
        try(Connection connection = this.dataSource.getConnection()){

            PreparedStatement stm = connection.prepareStatement(
                    "UPDATE RSVPs SET eventId = ?, userId = ? WHERE id = ?"
            );

            stm.setLong(1, rsvp.eventId());
            stm.setLong(2, rsvp.userId());
            stm.setLong(3, rsvp.id());

            stm.executeUpdate();
            return Optional.of(rsvp);
        }
    }

    /*
     * @params RSVP rsvp
     * @returns void
     * Delete the RSVP by eventid and userid
     */
    @Override
    public void deleteById(RSVPs rsvp) throws SQLException {
        try(Connection connection = this.dataSource.getConnection()){
            PreparedStatement stm = connection.prepareStatement(
                    "DELETE FROM RSVPs WHERE EVENTID = ? AND USERID = ?"
            );

            stm.setLong(1, rsvp.eventId());
            stm.setLong(2, rsvp.userId());

            stm.executeUpdate();

        } catch (SQLException e){
            throw new SQLException("Error while executing deleteById()", e);
        }
    }

}
