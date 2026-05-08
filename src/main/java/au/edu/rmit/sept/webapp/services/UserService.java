package au.edu.rmit.sept.webapp.services;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;

import au.edu.rmit.sept.webapp.models.User;


public interface UserService {

    Collection<User> getAll();
    Optional<User> getUser(long id);
    Optional<User> getUserByName(String username);

    String getEmail(String email);

    long deleteUser(long id) throws SQLException;

    Optional<User> createUser(User user);

    long updateUser(long id, String role);

    Optional<User> updateUserById(String changedUsername,
                                  String changedPassword, String changedEmail,
                                  User user);
}
