package au.edu.rmit.sept.webapp;

import au.edu.rmit.sept.webapp.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import au.edu.rmit.sept.webapp.repositories.UserRepositoryImpl;

import javax.sql.DataSource;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthenticationControllerTests {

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

    //Deletes an existing user
    private void deleteUser(String user) throws SQLException {
        if (doesUserExist(user)) {
            userRepository.deleteUser(getIdByUsername(user));
        }
    }

    //Test login() and signup() while authorised
    @ParameterizedTest
    @CsvSource({
            "/login, auth-pages/login",
            "/signup, auth-pages/signup"
    })
    public void getPage(String URL, String expectedResult) {
        try {
            mockMvc.perform(MockMvcRequestBuilders.get(URL))
                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andExpect(MockMvcResultMatchers.view().name(expectedResult));
        } catch (Exception e) {
            fail();
        }
    }

    //Test login() and signup() while anonymous
    @ParameterizedTest
    @CsvSource({
            "/login, redirect:/home",
            "/signup, redirect:/home"
    })
    public void getPageAnonymously(String URL, String expectedResult) {
        try {
            mockMvc.perform(MockMvcRequestBuilders.get(URL)
                            .with(SecurityMockMvcRequestPostProcessors.anonymous()))
                    .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                    .andExpect(MockMvcResultMatchers.view().name(expectedResult));
        } catch (Exception e) {
            fail();
        }
    }

    @ParameterizedTest
    @CsvSource({
            "J, John@rmit.edu.au, TestPassword1!, TestPassword1!, usernameError",
            "John Doe, John.edu.au, TestPassword1!, TestPassword1!, emailError",
            "John Doe, John@rmit.edu.au, TestPassword1!, NewTestPassword1!, passwordError",
            "John Doe, John@rmit.edu.au, NewTestPassword1!, TestPassword1!, passwordError",
            "John Doe, John@rmit.edu.au, TestPassword1, TestPassword1, passwordError",
            "John Doe, John@rmit.edu.au, TESTPASSWORD1!, TESTPASSWORD1!, passwordError",
            "John Doe, John@rmit.edu.au, Pass1!, Pass1!, passwordError",
            "John Doe, John@rmit.edu.au, testpassword1!, testpassword1!, passwordError",
            "John Doe, John@rmit.edu.au, TestPassword!, TestPassword!, passwordError",
    })
    public void signupInvalidDetails(String username,
                                     String email,
                                     String password,
                                     String confirmPassword,
                                     String errorName) throws SQLException {
        String URL = "/signup";
        String expectedResult = "auth-pages/signup";

        try {
            mockMvc.perform(post(URL)
                            .param("username", username)
                            .param("email", email)
                            .param("password", password)
                            .param("confirmPassword", confirmPassword)
                            .with(SecurityMockMvcRequestPostProcessors.csrf()))
                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andExpect(MockMvcResultMatchers.view().name(expectedResult))
                    .andExpect(model().attributeExists(errorName));
        } catch (Exception e) {
            deleteUser(username);
            fail();
        }
        //If tests fail then remove added user
        deleteUser(username);
    }

    @ParameterizedTest
    @CsvSource({
            "John Doe, John@rmit.edu.au, TestPassword1!, John Doe, Doe@rmit.edu.au, usernameError",
            "John Doe, John@rmit.edu.au, TestPassword1!, John Test, John@rmit.edu.au, emailError"
    })
    public void signupExistingDetails(String username,
                                      String email,
                                      String password,
                                      String newUsername,
                                      String newEmail,
                                      String errorName) throws SQLException {
        String URL = "/signup";
        String expectedResult = "auth-pages/signup";

        //Delete test user if exists
        deleteUser(username);
        deleteUser(newUsername);
        //Add user to database
        try {
            mockMvc.perform(post(URL)
                            .param("username", username)
                            .param("email", email)
                            .param("password", password)
                            .param("confirmPassword", password)
                            .with(SecurityMockMvcRequestPostProcessors.csrf()));
        } catch (Exception e) {
            fail();
        }

        //Try adding new user with existing details in database
        try {
            mockMvc.perform(post(URL)
                            .param("username", newUsername)
                            .param("email", newEmail)
                            .param("password", password)
                            .param("confirmPassword", password)
                            .with(SecurityMockMvcRequestPostProcessors.csrf()))
                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andExpect(MockMvcResultMatchers.view().name(expectedResult))
                    .andExpect(model().attributeExists(errorName));
        } catch (Exception e) {
            fail();
        }

        deleteUser(username);
        deleteUser(newUsername);
    }

    @ParameterizedTest
    @CsvSource({
            "John Doe, John@rmit.edu.au, TestPassword1!"
    })
    public void signupValidDetails(String username, String email, String password) throws SQLException {
        String URL = "/signup";
        String expectedResult = "redirect:/login";

        //Delete test user if exists
        deleteUser(username);
        //Add user to database
        try {
            mockMvc.perform(post(URL)
                            .param("username", username)
                            .param("email", email)
                            .param("password", password)
                            .param("confirmPassword", password)
                            .with(SecurityMockMvcRequestPostProcessors.csrf()))
                    .andExpect(MockMvcResultMatchers.view().name(expectedResult));
        } catch (Exception e) {
            fail();
        }

        deleteUser(username);
    }
}
