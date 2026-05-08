package au.edu.rmit.sept.webapp;

import au.edu.rmit.sept.webapp.models.Email;
import au.edu.rmit.sept.webapp.repositories.EmailRepository;
import au.edu.rmit.sept.webapp.repositories.EmailRepositoryImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class EmailRepositoryTests {

    @Autowired
    private EmailRepository emailRepository;

    @Autowired
    private DataSource dataSource;

    @BeforeAll
    public void setup() {
        System.out.println("setup");
        emailRepository = new EmailRepositoryImpl(dataSource);
        try {
            List<Email> emails = emailRepository.getPendingEmails();
            emailRepository.updateEmail(emails, "SENT");
            
            emailRepository.deleteSentEmail();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @AfterAll
    public void cleanup(){
        try {
            List<Email> emails = emailRepository.getPendingEmails();
            emailRepository.updateEmail(emails, "SENT");
            emailRepository.deleteSentEmail();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Date currentDate(){
        Date date = new java.sql.Date(System.currentTimeMillis());
        return date;
    }

    @ParameterizedTest
    @CsvSource({
           "john@com,subject,body,2025-01-01,true",
            "john,subject,body,2025-01-01,false",
            "john@com,subject,body,,false",
            "john@com,,body,2025-01-01,true",
            "john@com,subject,,2025-01-01,true",
    })
    public void addingEmailTest(String to, String subject, String body, Date scheduledTime, String shouldPass){
        try {
            boolean expected = shouldPass.equals("true");

            Email email = new Email(1,to,subject,body,"PENDING",scheduledTime);

            int startingNumEmail = emailRepository.getPendingEmails().size();

            emailRepository.addEmail(email);

            //If false the email shouldn't be added to database
            if(expected){
                assertEquals(startingNumEmail+1, emailRepository.getPendingEmails().size());
            }
            else{
                assertEquals(startingNumEmail, emailRepository.getPendingEmails().size());
            }
        } catch (SQLException e) {
            fail();
            throw new RuntimeException(e);
        }
    }

    @Test
    public void getPendingEmailsTest(){
        try {
            Email email = new Email(1,"john@com","subject","body","PENDING",currentDate());

            int startingNumEmail = emailRepository.getPendingEmails().size();

            emailRepository.addEmail(email);

            assertEquals(startingNumEmail+1, emailRepository.getPendingEmails().size());

        } catch (SQLException e) {
            fail();
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "PENDING",
            "SENT"
    })
    //Testing if no SQLExceptions occur
    public void updateEmailTests(String newStatus){
        try {
            Email email = new Email(1,"john@com","subject","body","PENDING",currentDate());
            emailRepository.addEmail(email);

            List<Email> emails = emailRepository.getPendingEmails();

            emailRepository.updateEmail(emails, newStatus);
        } catch (SQLException e) {
            fail();
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "PENDING, false",
            "SENT, true"
    })
    public void deleteSentEmailsTest(String newStatus, String shouldBeDeleted){
        try {
            boolean expected = shouldBeDeleted.equals("true");
            Email email = new Email(1,"john@com","subject","body","PENDING",currentDate());
            emailRepository.addEmail(email);

            List<Email> emails = emailRepository.getPendingEmails();

            emailRepository.updateEmail(emails, newStatus);
            emailRepository.deleteSentEmail();
            if(expected){
                assertTrue(emailRepository.getPendingEmails().size()<emails.size());
            }
            else{
                assertTrue(emailRepository.getPendingEmails().size()==emails.size());
            }
        } catch (SQLException e) {
            fail();
            throw new RuntimeException(e);
        }
    }
}
