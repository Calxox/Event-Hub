package au.edu.rmit.sept.webapp;

import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.repositories.UserRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.sql.SQLException;
import java.util.Optional;
import javax.sql.DataSource;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class UserRepositoryTests {

    @Autowired
    DataSource dataSource;
    @Autowired
    PasswordEncoder passwordEncoder;
    UserRepositoryImpl userRepository;

    //Used for findAll test
    int dbSize;

    @BeforeEach
    public void setup() {
        userRepository = new UserRepositoryImpl(dataSource, passwordEncoder);
        dbSize = userRepository.findAll().size();
    }

    //Checks if a user with a matching username exists
    private boolean doesUserExist(User user) {
        Optional<User> foundUser = userRepository.findByUsername(user.username());
        return foundUser.isPresent();
    }

    private long getIdByUsername(User user) {
        return userRepository.findByUsername(user.username()).get().id();
    }

    //Remove existing user and add a new one
    private void addUser(User user) throws SQLException {
        deleteUser(user);
        userRepository.createUser(user);
    }

    //Deletes an existing user
    private void deleteUser(User user) throws SQLException {
        if (doesUserExist(user)) {
            userRepository.deleteUser(getIdByUsername(user));
        }
    }

    /*
    Checks if user from database matches the expected user
    id created when a user added to database so we can't check an expected id
     */
    private void doUsersMatch(User expectedUser, User returnedUser) {
        assertAll(
                () -> assertEquals(expectedUser.username(), returnedUser.username()),
                () -> assertEquals(expectedUser.email(), returnedUser.email()),
                () -> assertTrue(passwordEncoder.matches(expectedUser.password(), returnedUser.password())),
                () -> assertEquals(expectedUser.role(), returnedUser.role())
        );
    }

    private void doUsersMatch(User expectedUser, Optional<User> returnedUser) {
        assertFalse(returnedUser.isEmpty());
        if (returnedUser.isPresent()) {
            doUsersMatch(expectedUser, returnedUser.get());
        }
    }

    @Test
    public void findAll() {
        Collection<User> users = userRepository.findAll();

        assertEquals(dbSize, users.size());
    }

    //region findByUsername tests
    @Test
    public void findByUsername() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        addUser(testUser);

        Optional<User> returnedUser = userRepository.findByUsername(testUser.username());
        doUsersMatch(testUser, returnedUser);
        deleteUser(testUser);
    }

    @Test
    public void findByUsernameDoesntExist() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        deleteUser(testUser);

        Optional<User> user = userRepository.findByUsername("John Doe");
        assertTrue(user.isEmpty());
    }

    //endregion
    //region findByEmail tests
    @Test
    public void findByEmail() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        addUser(testUser);

        String returnedEmail = userRepository.findEmail(testUser.email());
        assertEquals(testUser.email(), returnedEmail);

        deleteUser(testUser);
    }

    @Test
    public void findByEmailDoesntExist() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        deleteUser(testUser);

        String returnedEmail = userRepository.findEmail(testUser.email());
        assertNull(returnedEmail);
    }

    //endregion
    //region findById tests
    @Test
    public void findById() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        addUser(testUser);
        //Added user gets a new id, so we need to get it from database
        long id = getIdByUsername(testUser);
        Optional<User> returnedUser = userRepository.findById(id);
        doUsersMatch(testUser, returnedUser);

        deleteUser(testUser);
    }

    @Test
    public void findByIdDoesntExist() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        addUser(testUser);
        //Added user gets a new id, so we need to get it from database
        long id = getIdByUsername(testUser);
        //Removing user so there isn't a matching id
        deleteUser(testUser);

        Optional<User> returnedUser = userRepository.findById(id);
        assertTrue(returnedUser.isEmpty());
    }

    //endregion
    //region deleteUser tests
    @Test
    public void deleteExistingUser() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        addUser(testUser);
        //Added user gets a new id, so we need to get it from database
        long id = getIdByUsername(testUser);
        long deletedId = userRepository.deleteUser(id);

        assertEquals(id, deletedId);
    }

    @Test
    public void deleteUserDoesntExist() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        addUser(testUser);
        //Added user gets a new id, so we need to get it from database
        long id = getIdByUsername(testUser);
        deleteUser(testUser);
        long deletedId = userRepository.deleteUser(id);

        assertEquals(0, deletedId);
    }

    //endregion
    //region createUser tests
    @Test
    public void createUser() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        deleteUser(testUser);

        userRepository.createUser(testUser);
        //createUser() does return a user, however we want to check if the user gets saved to the database
        Optional<User> returnedUser = userRepository.findByUsername(testUser.username());

        doUsersMatch(testUser, returnedUser);
        deleteUser(testUser);
    }

    @Test
    public void createUserNoUsername() throws SQLException {
        User testUser = new User(1, null, "TestPassword", "John@rmit.edu.au", "user");
        deleteUser(testUser);

        Optional<User> returnedUser = userRepository.createUser(testUser);

        //just in case test fails, delete user
        //deleting returnedUser didn't work so we just need to find one with an empty username
        Collection<User> users = userRepository.findAll();
        for (User user : users) {
            if (user.username() == null) {
                userRepository.deleteUser(user.id());
            }
        }

        assertTrue(returnedUser.isEmpty());
    }

    @Test
    public void createUserNoPassword() throws SQLException {
        User testUser = new User(1, "John Doe", null, "John@rmit.edu.au", "user");
        deleteUser(testUser);
        Optional<User> returnedUser = Optional.empty();

        try {
            returnedUser = userRepository.createUser(testUser);

            assertTrue(returnedUser.isEmpty());
        } catch (Exception e) {
            //throws exception as password cannot be null
            assertTrue(e instanceof IllegalArgumentException);
        }

        //Delete if test fails
        if (!returnedUser.isEmpty()) {
            userRepository.deleteUser(returnedUser.get().id());
        }
    }

    @Test
    public void createUserNoEmail() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", null, "user");
        deleteUser(testUser);

        Optional<User> returnedUser = userRepository.createUser(testUser);

        deleteUser(testUser);
        assertTrue(returnedUser.isEmpty());
    }

    @Test
    public void createUserNoRole() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", null);
        deleteUser(testUser);

        Optional<User> returnedUser = userRepository.createUser(testUser);

        deleteUser(testUser);
        assertTrue(returnedUser.isEmpty());
    }

    //endregion
    //region updateUserRole tests
    @Test
    public void updateUserRole() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        String expectedRole = "organizer";

        addUser(testUser);
        long id = getIdByUsername(testUser);

        userRepository.updateUserRole(id, expectedRole);
        Optional<User> returnedUser = userRepository.findByUsername(testUser.username());

        assertEquals(expectedRole, returnedUser.get().role());
        deleteUser(testUser);
    }

    @Test
    public void updateUserRoleSameRole() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        String expectedRole = "user";

        addUser(testUser);
        long id = getIdByUsername(testUser);

        userRepository.updateUserRole(id, expectedRole);
        Optional<User> returnedUser = userRepository.findByUsername(testUser.username());

        assertEquals(expectedRole, returnedUser.get().role());
        deleteUser(testUser);
    }

    @Test
    public void updateUserRoleNoRole() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        String expectedRole = null;

        addUser(testUser);
        long id = getIdByUsername(testUser);

        userRepository.updateUserRole(id, expectedRole);
        Optional<User> returnedUser = userRepository.findByUsername(testUser.username());

        assertNotEquals(expectedRole, returnedUser.get().role());
        deleteUser(testUser);
    }

    @Test
    public void updateUserRoleDoesntExist() throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        String expectedRole = "organizer";

        addUser(testUser);
        //Get id then remove from database
        long id = getIdByUsername(testUser);
        deleteUser(testUser);

        long returnedId = userRepository.updateUserRole(id, expectedRole);

        assertEquals(0, returnedId);
        deleteUser(testUser);
    }

    //endregion
    //region updateUserById tests
    @ParameterizedTest
    @CsvSource({
            "Johnny Doe, TestPassword, John@rmit.edu.au",
            "John Doe, NewPassword, John@rmit.edu.au",
            "John Doe, TestPassword, John@gmail.edu.au"
    })
    public void updateUserById(String changedUsername, String changedPassword, String changedEmail) throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        User expectedUser = new User(1, changedUsername, changedPassword, changedEmail, "user");
        addUser(testUser);

        long id = getIdByUsername(testUser);
        //update id
        testUser = new User(id, testUser.username(), testUser.password(), testUser.email(), "user");

        try {
            Optional<User> returnedUser = userRepository.updateUserById(changedUsername, changedPassword, changedEmail, testUser);

            assertFalse(returnedUser.isEmpty());
            doUsersMatch(expectedUser, returnedUser);

            deleteUser(expectedUser);
        } catch (Exception e) {
            //test fails if exception is thrown
            fail(e.getMessage());
            deleteUser(testUser);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "null, TestPassword, John@rmit.edu.au",
            "John Doe, null, John@rmit.edu.au",
            "John Doe, TestPassword, null"
    })
    public void updateUserByIdNullInputs(String changedUsername, String changedPassword, String changedEmail) throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        addUser(testUser);

        //swap "null" to actual null inputs
        changedUsername = (changedUsername.equals("null") ? null : changedUsername);
        changedPassword = (changedPassword.equals("null") ? null : changedPassword);
        changedEmail = (changedEmail.equals("null") ? null : changedEmail);

        long id = getIdByUsername(testUser);
        //update id
        testUser = new User(id, testUser.username(), testUser.password(), testUser.email(), "user");

        try {
            Optional<User> returnedUser = userRepository.updateUserById(changedUsername, changedPassword, changedEmail, testUser);

            assertFalse(returnedUser.isEmpty());
            //Check if no null inputs were added
            doUsersMatch(testUser, returnedUser);

            deleteUser(testUser);
        } catch (Exception e) {
            //test fails if exception is thrown
            fail(e.getMessage());
            deleteUser(testUser);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "Johnny Doe, TestPassword, John@rmit.edu.au"
    })
    public void updateUserByIdNullUser(String changedUsername, String changedPassword, String changedEmail) throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        addUser(testUser);

        long id = getIdByUsername(testUser);
        //update id
        testUser = new User(id, testUser.username(), testUser.password(), testUser.email(), "user");

        try {
            Optional<User> returnedUser = userRepository.updateUserById(changedUsername, changedPassword, changedEmail, null);

            assertTrue(returnedUser.isEmpty());

            deleteUser(testUser);
        } catch (Exception e) {
            deleteUser(testUser);
            //returning passes test
            return;
        }
    }

    @ParameterizedTest
    @CsvSource({
            "Johnny Doe, TestPassword, John@rmit.edu.au"
    })
    public void updateUserByIdDoesntExist(String changedUsername, String changedPassword, String changedEmail) throws SQLException {
        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        addUser(testUser);

        long id = getIdByUsername(testUser);
        //update id
        testUser = new User(id, testUser.username(), testUser.password(), testUser.email(), "user");
        //remove so user doesn't exist in database
        deleteUser(testUser);
        try {
            Optional<User> returnedUser = userRepository.updateUserById(changedUsername, changedPassword, changedEmail, testUser);

            assertTrue(returnedUser.isEmpty());

            deleteUser(testUser);
        } catch (Exception e) {
            deleteUser(testUser);
            //returning passes test
            return;
        }
    }
    //endregion
}
