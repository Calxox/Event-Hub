package au.edu.rmit.sept.webapp.repositories;

import au.edu.rmit.sept.webapp.models.Email;
import jakarta.mail.internet.PreencodedMimeBodyPart;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class EmailRepositoryImpl implements EmailRepository{

    private final DataSource dataSource;

    public EmailRepositoryImpl(DataSource dataSource) {
        this.dataSource=dataSource;
        try{
            createTable();
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    //Turns a row from db into an email object
    private Email ExtractEmail(ResultSet rs) throws SQLException {
        return new Email(rs.getInt(1),
                rs.getString(2),
                rs.getString(3),
                rs.getString(4),
                rs.getString(5),
                rs.getDate(6));
    }

    public void addEmail(Email email) throws SQLException{
        try{
            Connection connection = dataSource.getConnection();
            String stmString = "INSERT INTO emails (recipient,subject,body,status,scheduledTime) VALUES (?,?,?,?,?)";
            PreparedStatement stm = connection.prepareStatement(stmString);

            stm.setString(1,email.to());
            stm.setString(2,email.subject());
            stm.setString(3,email.body());
            stm.setString(4,"PENDING");
            stm.setDate(5, email.scheduledTime());

            stm.executeUpdate();

            connection.close();
        }
        catch(SQLException e){
            throw new SQLException("Error adding email to database", e.getMessage());
        }
    }

    public void addEmail(List<Email> emails) throws SQLException{
        try{
            Connection connection = dataSource.getConnection();

            if(emails.size() == 0)
                return;

            String stmString = "INSERT INTO emails (recipient,subject,body,status,scheduledTime) VALUES";

            for(int i = 0; i<emails.size(); i++) {
                if(i == emails.size()-1) {
                   stmString += " (?,?,?,?,?)";
                }
                else{
                    stmString += " (?,?,?,?,?),";
                }
            }

            PreparedStatement stm = connection.prepareStatement(stmString);

            for(int i = 0; i<emails.size();i++){
                stm.setString((i*5)+1, emails.get(i).to());
                stm.setString((i*5)+2, emails.get(i).subject());
                stm.setString((i*5)+3, emails.get(i).body());
                stm.setString((i*5)+4, "PENDING");
                stm.setDate((i*5)+5, emails.get(i).scheduledTime());
            }

            stm.executeUpdate();
            connection.close();
        }
        catch(SQLException e){
            throw new SQLException("Error adding email to database", e.getMessage());
        }
    }

    public List<Email> getPendingEmails() throws SQLException{
        try{
            Connection connection = dataSource.getConnection();
            //Get emails which are pending and are scheduled for today or earlier
            String stmString = "SELECT * FROM emails WHERE status = 'PENDING' AND scheduledTime <= CURRENT_DATE LIMIT 10";
            PreparedStatement stm = connection.prepareStatement(stmString);
            ResultSet rs = stm.executeQuery();
            List<Email> emails = new ArrayList <Email>();
            while(rs.next()){
                emails.add(ExtractEmail(rs));
            }
            connection.close();
            return emails;
        }
        catch(SQLException e){
            throw new SQLException("Error getting emails from database", e.getMessage());
        }
    }

    /*
    The different statuses are:
    PENDING
    SENT
     */
    public void updateEmail(List<Email> emails, String newStatus) throws SQLException{
        try{
            Connection connection = dataSource.getConnection();
            String stmString = "UPDATE emails SET status = ? WHERE ";

            if(emails.size() <= 0) {
                connection.close();
                return;
            }
            for(int i = 0; i < emails.size(); i++){
                if(i == emails.size()-1){
                    stmString +=  "id = ?";
                }
                else {
                    stmString += "id = ? OR ";
                }
            }

            PreparedStatement stm = connection.prepareStatement(stmString);
            stm.setString(1,newStatus);

            for(int i = 0; i < emails.size(); i++){
                stm.setInt(i+2,emails.get(i).id());
            }

            stm.executeUpdate();
            connection.close();
        }
        catch(SQLException e){
            e.printStackTrace();
            throw new SQLException("Error updating email to database", e.getMessage());
        }
    }

    public void deleteSentEmail() throws SQLException {
        try{
            Connection connection = dataSource.getConnection();
            String stmString = "DELETE FROM emails WHERE status='SENT'";
            PreparedStatement stm = connection.prepareStatement(stmString);

            stm.executeUpdate();
            connection.close();
        }
        catch(SQLException e){
            e.printStackTrace();
            throw new SQLException("Error deleting emails from database", e.getMessage());
        }
    }

    public void createTable() throws SQLException{
        try{
            Connection connection = dataSource.getConnection();
            String stmString = "CREATE TABLE IF NOT EXISTS emails (id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "recipient VARCHAR(255)," +
                    "subject VARCHAR(255)," +
                    "body TEXT," +
                    "status VARCHAR(255)," +
                    "scheduledTime DATE)";
            PreparedStatement stm = connection.prepareStatement(stmString);
            stm.executeUpdate();
            connection.close();
        }
        catch(SQLException e){
            throw new SQLException("Error creating table", e.getMessage());
        }
    }
}
