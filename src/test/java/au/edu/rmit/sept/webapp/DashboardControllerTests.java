package au.edu.rmit.sept.webapp;

import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.repositories.UserRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import javax.sql.DataSource;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
public class DashboardControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    DataSource dataSource;
    @Autowired
    PasswordEncoder passwordEncoder;
    UserRepositoryImpl userRepository;

    @BeforeEach
    public void setup() {
        //Used for resetting database to prevent there from being existing users
        userRepository = new UserRepositoryImpl(dataSource, passwordEncoder);
    }

    //Checks if a user with a matching username exists
    private boolean doesUserExist(String user) {
        Optional<User> foundUser = userRepository.findByUsername(user);
        return foundUser.isPresent();
    }

    private long getIdByUsername(String user) {
        return userRepository.findByUsername(user).get().id();
    }

    //Remove existing user and add a new one
    private void addUser(User user) throws SQLException {
        deleteUser(user.username());
        userRepository.createUser(user);
    }

    //Deletes an existing user
    private void deleteUser(String user) throws SQLException {
        if (doesUserExist(user)) {
            userRepository.deleteUser(getIdByUsername(user));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "/dashboard,dashboard/dashboard",
            "/dashboard/manageUsers,dashboard/manageUsers"
    })
    @WithMockUser(username="John", roles="admin")
    public void getPageAsAdmin(String URL, String expectedResult) {
        try {
            mockMvc.perform(MockMvcRequestBuilders.get(URL))
                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andExpect(MockMvcResultMatchers.view().name(expectedResult));
        } catch (Exception e) {
            fail();
        }
    }

    @ParameterizedTest
    @CsvSource({
            "/dashboard/manageUsers"
    })
    @WithMockUser(username="John", roles="user")
    public void getPageNotAdmin(String URL) {
        try {
            mockMvc.perform(MockMvcRequestBuilders.get(URL))
                    .andExpect(MockMvcResultMatchers.status().isForbidden());
        } catch (Exception e) {
            fail();
        }
    }


    @ParameterizedTest
    @CsvSource({
            "user",
            "organiser",
            "admin"
    })
    @WithMockUser(username="admin", roles="admin")
    public void updateRole(String newRole) {
        String URL = "/dashboard/manageUsers";

        User testUser = new User(1, "John Doe", "TestPassword", "John@rmit.edu.au", "user");
        try {
            addUser(testUser);
        } catch (SQLException e) {
            fail();
            throw new RuntimeException(e);
        }

        try {
            mockMvc.perform(post(URL)
                            .with(csrf())
                            .param("id", String.valueOf(getIdByUsername(testUser.username())))
                            .param("role", newRole));
        } catch (Exception e) {
            fail();
        }

        Optional<User> newUser = userRepository.findByUsername(testUser.username());
        assertEquals(newRole,newUser.get().role());

        try {
            deleteUser(testUser.username());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
