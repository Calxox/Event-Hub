package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Email;
import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.Feedback;
import au.edu.rmit.sept.webapp.models.RSVPs;
import org.springframework.mail.SimpleMailMessage;

import java.sql.Date;
import java.sql.SQLException;

public interface EmailService {
    public void sendEmail(Email email);

    public void sendCommentEmail(Feedback feedback);
    public void sendUpcomingEventEmail(String to, String eventName, Date date);
    public void sendEventConfirmationEmail(String to, String eventName);
    public Email getDeleteEventEmail(String to, String eventName);
    public Email getNewEventEmail(String to, String eventName);
    public void onRSVP(RSVPs rsvp);
    public void onNewEvent(Event event);
    public void onDeleteEvent(Event event);
}
