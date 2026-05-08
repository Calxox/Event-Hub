package au.edu.rmit.sept.webapp;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.RSVPs;
import au.edu.rmit.sept.webapp.repositories.EventRepository;
import au.edu.rmit.sept.webapp.repositories.EventRepositoryImpl;
import au.edu.rmit.sept.webapp.repositories.RSVPRepository;
import au.edu.rmit.sept.webapp.repositories.RSVPRepositoryImpl;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;

import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RSVPRepositoryTests {
    @Autowired
    private RSVPRepository rsvpRepository;
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private DataSource dataSource;

    @BeforeAll
    public void setup() {
        rsvpRepository = new RSVPRepositoryImpl(dataSource);
        eventRepository = new EventRepositoryImpl(dataSource);
    }

    @Test
    public void findAllTest(){
        try{
            Collection<RSVPs> rsvps = rsvpRepository.findAll();
            if(rsvps==null){
                fail();
            }
        }
        catch(Exception e){
            fail();
        }
    }

    @Test
    public void findByUserIdTest(){
        try {
            Event testEvent = new Event(1,
                    "John Testing",
                    1,
                    "Test Event",
                    "Description",
                    "Location",
                    Time.valueOf(LocalTime.now()),
                    Date.valueOf(LocalDate.now()),
                    Date.valueOf(LocalDate.now()));

            Event event = eventRepository.createEvent(testEvent).get();

            RSVPs testRSVP = new RSVPs(1,event.id(),1);
            RSVPs returnedRSVP = rsvpRepository.save(testRSVP);
            Collection<RSVPs> rsvps = rsvpRepository.findByUserId(returnedRSVP.userId());

            boolean containsRSVP = false;


            //The returned rsvp from saving doesn't contain the updated id
            for(RSVPs rsvp : rsvps){
                if(rsvp.userId()==returnedRSVP.userId()){
                    containsRSVP = true;
                }
            }

            assertTrue(containsRSVP);

            rsvpRepository.deleteById(returnedRSVP);
            eventRepository.deleteEvent(event);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "true,true,true,true",
            "false,true,true,true",
            "true,false,true,false",
            "true,true,false,false"
    })
    public void saveRSVPTest(String _hasID, String _hasEventID, String _hasUserID, String _passes){
        try {
            Event testEvent = new Event(1,
                    "John Testing",
                    1,
                    "Test Event",
                    "Description",
                    "Location",
                    Time.valueOf(LocalTime.now()),
                    Date.valueOf(LocalDate.now()),
                    Date.valueOf(LocalDate.now()));

            Event event = eventRepository.createEvent(testEvent).get();

            long inputId = (_hasID.equals("true")) ? 1 : -1;
            long eventId = (_hasEventID.equals("true")) ? event.id() : -1;
            long userId = (_hasUserID.equals("true")) ? 1 : -1;

            RSVPs testRSVP = new RSVPs(inputId,eventId,userId);
            testRSVP = rsvpRepository.save(testRSVP);

            rsvpRepository.deleteById(testRSVP);
            eventRepository.deleteEvent(event);

            if(!_passes.equals("true")){
                fail();
            }

        } catch (SQLException e) {
            if(_passes.equals("true")){
                fail();
            }
            else{
                return;
            }

            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "true,true,true",
            "false,true,false",
            "true,false,false"
    })
    public void updateRSVPTest(String _hasEventID, String _hasUserID, String _passes){
        try {
            Event testEvent = new Event(1,
                    "John Testing",
                    1,
                    "Test Event",
                    "Description",
                    "Location",
                    Time.valueOf(LocalTime.now()),
                    Date.valueOf(LocalDate.now()),
                    Date.valueOf(LocalDate.now()));

            Event event = eventRepository.createEvent(testEvent).get();

            long eventId = (_hasEventID.equals("true")) ? event.id() : -1;
            long userId = (_hasUserID.equals("true")) ? 1 : -1;

            RSVPs testRSVP = new RSVPs(1,event.id(),1);
            testRSVP = rsvpRepository.save(testRSVP);

            RSVPs updatedInputRSVP = new RSVPs(testRSVP.id(),eventId,userId);

            updatedInputRSVP = rsvpRepository.update(updatedInputRSVP).get();

            rsvpRepository.deleteById(updatedInputRSVP);
            eventRepository.deleteEvent(event);

            if(!_passes.equals("true")){
                fail();
            }
        } catch (SQLException e) {
            if(_passes.equals("true")){
                fail();
            }
            else{
                return;
            }

            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "true",
            "false"
    })
    public void deleteRSVPTest(String eventExists){
        boolean exists = (eventExists.equals("true"));

        Event testEvent = new Event(1,
                "John Testing",
                1,
                "Test Event",
                "Description",
                "Location",
                Time.valueOf(LocalTime.now()),
                Date.valueOf(LocalDate.now()),
                Date.valueOf(LocalDate.now()));

        if(!exists){
            try {
                rsvpRepository.deleteById(null);
                fail();
            } catch (Exception e) {
                return;
            }
        }
        else{
            try {
                Event event = eventRepository.createEvent(testEvent).get();

                RSVPs testRSVP = new RSVPs(1,event.id(),1);
                testRSVP = rsvpRepository.save(testRSVP);
                rsvpRepository.deleteById(testRSVP);
                Collection<RSVPs> rsvps = rsvpRepository.findAll();

                assertFalse(rsvps.contains(testRSVP));

                eventRepository.deleteEvent(event);
            } catch (SQLException e) {
                fail();
                throw new RuntimeException(e);
            }
        }
    }
}
