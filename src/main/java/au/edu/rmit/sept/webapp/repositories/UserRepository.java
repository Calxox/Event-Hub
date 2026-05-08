package au.edu.rmit.sept.webapp.repositories;

import java.sql.SQLException;
import java.util.Optional;
import java.util.Collection;
import au.edu.rmit.sept.webapp.models.User;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository {

    Collection<User> findAll();
    Optional<User> findByUsername(String username);
    String findEmail(String email);
    Optional<User> findById(long id);


    long deleteUser(long id) throws SQLException;

    Optional<User> createUser(User user);

    long updateUserRole(long userId, String role);
    Optional<User> updateUserById(String changedUsername, String changedPassword, String changedEmail, User user);
}
