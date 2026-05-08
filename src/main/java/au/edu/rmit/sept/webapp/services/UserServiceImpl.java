package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.Collection;
import java.util.Optional;

/*
 * This connects the backend to the frontend checking into the database
 */

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Collection<User> getAll() {
        return this.userRepository.findAll();
    }

    @Override
    public Optional<User> getUser(long id) {
        return this.userRepository.findById(id);
    }

    @Override
    public Optional<User> getUserByName(String username) {
        return this.userRepository.findByUsername(username);
    }

    @Override
    public String getEmail(String email) {
        return this.userRepository.findEmail(email);
    }

    @Override
    public long deleteUser(long id) throws SQLException {
        return this.userRepository.deleteUser(id);
    }

    @Override
    public Optional<User> createUser(User user) {
        return this.userRepository.createUser(user);
    }

    @Override
    public long updateUser(long id, String role) {
        return this.userRepository.updateUserRole(id, role);
    }

    @Override
    public Optional<User> updateUserById(String changedUsername, String changedPassword, String changedEmail, User user) {
        return this.userRepository.updateUserById(changedUsername, changedPassword, changedEmail, user);
    }
}
