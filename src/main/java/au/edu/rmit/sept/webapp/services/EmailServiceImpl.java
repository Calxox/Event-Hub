package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.*;
import au.edu.rmit.sept.webapp.repositories.EmailRepository;
import au.edu.rmit.sept.webapp.repositories.RSVPRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
@EnableScheduling
public class EmailServiceImpl implements EmailService {

    private final String fromEmail = "cosc2299.2025.p06.01@gmail.com";

    @Autowired
    private JavaMailSender sender;

    @Autowired
    private EmailRepository emailRepository;

    private final Environment env;

    @Autowired
    private UserService userService;
    @Autowired
    private EventService eventService;
    @Autowired
    private RSVPService rsvpService;

    @Autowired
    public EmailServiceImpl(EmailRepository emailRepository,
                            UserService userService,
                            EventService eventService,
                            RSVPService rsvpService,  Environment env) {
        sender = new JavaMailSenderImpl();
        this.emailRepository = emailRepository;
        this.userService = userService;
        this.eventService = eventService;
        this.rsvpService = rsvpService;
        this.env = env;
    }

    /*
    sendEmail creates and sends a simple mail message using the email class
     */
    public void sendEmail(Email email) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(email.to());
        message.setSubject(email.subject());
        message.setText(email.body());

        sender.send(message);
    }

    //region Email types

    public void sendCommentEmail(Feedback feedback){
        try {
            Event event = eventService.findById(feedback.eventId()).get();
            User commentOwner = userService.getUser(feedback.userId()).get();
            User eventOwner = userService.getUser(event.organizerId()).get();

            String subject = ("Someone has left feedback on " + event.eventName());
            String body = String.format("%s has left a comment on %s\n%s.", commentOwner.username(), event.eventName(), feedback.message());
            Email email = new Email(1,eventOwner.email(),subject,body,"PENDING", currentDate());
            addToQueue(email);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendUpcomingEventEmail(String to, String eventName, Date date){
        try {
            String subject = (eventName + " is happening soon");
            String body = String.format("This is a reminder that %s is happening on %s.", eventName, date);
            Email email = new Email(1,to,subject,body,"PENDING", date);
            addToQueue(email);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendEventConfirmationEmail(String to, String eventName){
        try {
            String subject = "You've RSVP'd to a new event";
            String body = String.format("You've registered your interest in attending %s.", eventName);
            Email email = new Email(1,to,subject,body,"PENDING", currentDate());
            addToQueue(email);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Email getDeleteEventEmail(String to, String eventName){
            String subject = eventName + " has been cancelled";
            String body = String.format("%s has been cancelled by the organisers.\nVisit the website to find new events to RSVP to!",eventName);
            Email email = new Email(1,to,subject,body,"PENDING",currentDate());
            return email;
    }

    public Email getNewEventEmail(String to, String eventName){
        String subject = "Here's a new upcoming event";
        String body = String.format("%s has been recently created.\nYou can view more information about it on the event page.", eventName);
        Email email = new Email(1,to,subject,body,"PENDING", currentDate());
        return email;
    }

    public void onRSVP(RSVPs rsvp){
        try {
            Optional<User> user = userService.getUser(rsvp.userId());

            //Don't send email if user isn't present
            if(!user.isPresent() || user.isEmpty())
                return;

            Optional<Event> event = eventService.findById(rsvp.eventId());

            if(!event.isPresent() || event.isEmpty())
                return;

            String eventName = event.get().eventName();
            Date eventDate = event.get().date();
            String to = user.get().email();

            sendEventConfirmationEmail(to, eventName);

            //Don't send upcoming event email if user RSVP's on the day of the event
            if(eventDate.getDate() > currentDate().getDate()){
                sendUpcomingEventEmail(to, eventName, eventDate);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void onNewEvent(Event event){
        //Get all user
        //Send emails

        Collection<User> users = userService.getAll();
        List<Email> emails = new ArrayList<Email>();

        for(User user : users){
            if(user.id() == event.organizerId())
                continue;

            emails.add(getNewEventEmail(user.email(),event.eventName()));
        }
        try{
            addToQueue(emails);
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    public void onDeleteEvent(Event event){
        List<Email> emails = new ArrayList<Email>();
        List<User> users = new ArrayList<User>();

        try {
            Collection<RSVPs> rsvpsList = rsvpService.findByEventId(event.id());
            for (RSVPs rsvps : rsvpsList) {
                Optional<User> user = userService.getUser(rsvps.userId());
                if(user.isPresent()){
                    users.add(user.get());
                }
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }

        for(User user : users){
            emails.add(getDeleteEventEmail(user.email(),event.eventName()));
        }
        try{
            if(emails.isEmpty() || emails.size() == 0)
                return;

            addToQueue(emails);
        }
        catch(Exception e){
            e.printStackTrace();
        };
    }

    //endregion

    //Add an email to the database
    private void addToQueue(Email email) throws SQLException {
        emailRepository.addEmail(email);
    }

    private void addToQueue(List<Email> emails) throws SQLException {
        emailRepository.addEmail(emails);
    }


    /*
    Sends 10 pending emails every minute
     */
    @Scheduled(fixedRate = 60000)
    private void processEmails() {
        if(isTesting()){
            System.out.println("Skipping processing emails");
            return;
        }

        try{
            List<Email> emails = emailRepository.getPendingEmails();

            if(emails.isEmpty() || emails.size() == 0)
                return;

            for (Email email : emails) {
                sendEmail(email);
            }

            emailRepository.updateEmail(emails, "SENT");
            emailRepository.deleteSentEmail();
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    //Used if an email should be sent instantly
    private Date currentDate(){
       Date date = new java.sql.Date(System.currentTimeMillis());
       return date;
    }
    private boolean isTesting(){
        for(String profile : env.getActiveProfiles()){
            if(profile.equals("test")){
                return true;
            }
        }
        return false;
    }
}
