package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Email;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.List;

@Repository
public interface EmailRepository {

    public void addEmail(Email email)throws SQLException;
    public void addEmail(List<Email> emails)throws SQLException;

    public List<Email> getPendingEmails() throws SQLException;

    public void updateEmail(List<Email> emails, String newStatus) throws SQLException;

    public void deleteSentEmail() throws SQLException;

}
