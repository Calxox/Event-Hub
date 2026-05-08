package au.edu.rmit.sept.webapp.repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

import javax.sql.DataSource;

import au.edu.rmit.sept.webapp.models.User;
import org.springframework.jdbc.datasource.init.UncategorizedScriptException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepositoryImpl implements UserRepository {
    private final DataSource dataSource; // dataSource from database
    private final PasswordEncoder passwordEncoder;

    public UserRepositoryImpl(DataSource dataSource, PasswordEncoder passwordEncoder) {
        this.dataSource = dataSource;
        this.passwordEncoder = passwordEncoder;
    }

    private User ExtractUser(ResultSet rs) throws SQLException {
        return new User(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5));
    }

    /**
     *
     * @return All Users
     * returns every user in the database
     */
    @Override
    public Collection<User> findAll() {
        try(Connection connection = this.dataSource.getConnection()){

            PreparedStatement stm = connection.prepareStatement(
                    "Select * from USERS");
            ResultSet rs = stm.executeQuery();
            Collection<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(ExtractUser(rs));
            }
            return users;
        }catch (SQLException e){
            throw new  UncategorizedScriptException("Error while executing findAll()", e);
        }
    }

    /**
     *
     * @params username
     * @return User
     * returns a user that is found in the database
     */

    @Override
    public Optional<User> findByUsername(String username) {
        try(Connection connection = dataSource.getConnection()){

            PreparedStatement stm = connection.prepareStatement(
                    "Select * from USERS where username=?");
            stm.setString(1, username);
            ResultSet rs = stm.executeQuery();

            if (rs.next()) {return Optional.of(ExtractUser(rs));}

            return Optional.empty();
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error while executing query", e);
        }
    }

    /**
     *
     * @params email
     * @return email
     * returns a email if it exists in the database
     */
    @Override
    public String findEmail(String email){
        try(Connection connection = this.dataSource.getConnection()){

            PreparedStatement stm = connection.prepareStatement(
                    "SELECT * from USERS where email=?"
            );

            stm.setString(1, email);
            ResultSet rs = stm.executeQuery();

            return rs.next() ? rs.getString("email") : null;

        }catch(SQLException e){
            throw new UncategorizedScriptException("Error while executing findEmail(email)", e);
        }
    }

    /**
     *
     * @params id
     * @return User
     * returns a user that is found in the database by an id
     */
    @Override
    public Optional<User> findById(long id) {
        try (Connection connection = this.dataSource.getConnection()){

            PreparedStatement stm = connection.prepareStatement(
                    "Select * from USERS where id=?"
            );
            stm.setLong(1, id);
            ResultSet rs = stm.executeQuery();
            if (rs.next()) {return Optional.of(ExtractUser(rs));}
            return Optional.empty();
        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error while executing findById(id)", e);
        }
    }


    /**
     *
     * @params username
     * @return User
     * returns a user that is deleted from the database (might implement instead of deleting just mark it as inactive)
     */
    @Override
    public long deleteUser(long id) throws SQLException {
        try (Connection connection = this.dataSource.getConnection()){
            PreparedStatement stm = connection.prepareStatement(
                    "DELETE FROM USERS WHERE id=?" // Delete user from USERS where id=user.id()
            );
            stm.setLong(1, id);
            int rowsAffected = stm.executeUpdate();

            // return the deleted user id if user exists
            if(rowsAffected >= 1) return id;

            // return 0 if user doesnt exist
            return 0;


        }catch (SQLException e){
            throw new SQLException("Error while executing query deleteUser(user):" + e);
        }
    }


    /**
     *
     * @params User
     * @return User
     * Creates a user into the database, encodes their password
     */
    @Override
    public Optional<User> createUser(User user) {
        try (Connection connection = this.dataSource.getConnection()){

            PreparedStatement stm = connection.prepareStatement(
                    "INSERT INTO USERS (username, password, email, role) VALUES (?, ?, ?, ?)",
                    PreparedStatement.RETURN_GENERATED_KEYS // generated key to get the id of the person
            );

            // Input User's credentials into the statment
            String encodedPassword = passwordEncoder.encode(user.password());
            stm.setString(1, user.username());
            stm.setString(2, encodedPassword);
            stm.setString(3, user.email());
            stm.setString(4, "user");

            // execute the statement checking if it was successful
            int rowsAffected = stm.executeUpdate();
            if (rowsAffected == 0) return Optional.empty();

            // Get the Generated Key and return the user created, else return empty
            try (ResultSet generatedKeys = stm.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long id = generatedKeys.getLong(1);
                    return Optional.of(new User(id, user.username(), encodedPassword, user.email(), "user"));
                } else {
                    return Optional.empty();
                }
            }

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error while executing createUser(user)", e);
        }
    }


    /**
     *
     * @params long userID, String roleChanged
     * @return User
     * returns a userId of the user's role changed
     */
    @Override
    public long updateUserRole(long userId, String roleChanged) {
        try (Connection connection = this.dataSource.getConnection()){

            PreparedStatement stm = connection.prepareStatement(
                    "UPDATE USERS SET role=? WHERE id=?"  // For USERS set role to roleChanged where id = userId (It's userId not userID get mad at me)
            );
            stm.setString(1, roleChanged);
            stm.setLong(2, userId);

            if(stm.executeUpdate() == 1) return userId; // return the user's id of change

            return 0; // return 0 if failed

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error while executing query updateUserRole(id,role): ",e);
        }
    }


    /**
     *
     * @params String changedUsername, String changegPassword, String changedEmail, User user
     * @return Changed User
     * Changes the users credentials that they wanted to change
     */
    @Override
    public Optional<User> updateUserById(String changedUsername, String changedPassword, String changedEmail, User user) {
        try (Connection connection = this.dataSource.getConnection()){

            // Prepare the statement that is going to be inputted into the database
            PreparedStatement stm = connection.prepareStatement(
                    "UPDATE USERS SET username=?, password=?, email=? WHERE id=?"
            );

            // set the parameters based if the user has changed their username, password or email
            stm.setString(1, (changedUsername == null ? user.username() : changedUsername));
            stm.setString(2, (changedPassword == null ? user.password() : passwordEncoder.encode(changedPassword)));
            stm.setString(3, (changedEmail == null ? user.email() : changedEmail));
            stm.setLong(4, user.id());

            // Execute
            ResultSet rs = stm.executeQuery();

            // return Changed user
            if(rs.next())  return Optional.of(ExtractUser(rs));

            return Optional.empty();

        } catch (SQLException e) {
            throw new UncategorizedScriptException("Error while executing query: updateUserById(id, changedUsername, changedPassword, changedEmail, user",e);
        }
    }
}
