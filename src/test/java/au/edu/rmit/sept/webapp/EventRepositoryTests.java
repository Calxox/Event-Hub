package au.edu.rmit.sept.webapp;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.repositories.EventRepository;
import au.edu.rmit.sept.webapp.repositories.EventRepositoryImpl;
import org.junit.jupiter.api.AfterAll;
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
public class EventRepositoryTests {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private DataSource dataSource;

    @BeforeAll
    public void setup(){
        eventRepository = new EventRepositoryImpl(dataSource);
    }

    @AfterAll
    public void teardown(){
        try {
            for(Event event : eventRepository.findAll()){
                if(event.organizer().contains("John Testing")){
                    eventRepository.deleteEvent(event);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @Test
    public void findAllTest(){
        Event testEvent = new Event(1,
                "John Testing",
                1,
                "Test Event",
                "Description",
                "Location",
                Time.valueOf(LocalTime.now()),
                Date.valueOf(LocalDate.now()),
                Date.valueOf(LocalDate.now()));

        try {
            Event event = eventRepository.createEvent(testEvent).get();
            Collection<Event> events = eventRepository.findAll();

            assertTrue(events.contains(event));

            eventRepository.deleteEvent(event);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "1,1",
            "1,2"
    })
    public void findByIdTest(String inputId, String actualId) throws SQLException{
        Event testEvent = new Event(1,
                "John Testing",
                Long.parseLong(inputId),
                "Test Event",
                "Description",
                "Location",
                Time.valueOf(LocalTime.now()),
                Date.valueOf(LocalDate.now()),
                Date.valueOf(LocalDate.now()));

        try{
            Event event = eventRepository.createEvent(testEvent).get();
            Event foundEvent = eventRepository.findById(Long.parseLong(actualId)).get();

            if(inputId.equals(actualId)){
                assertTrue(foundEvent.organizerId() == event.organizerId());
            }
            else{
                assertFalse(foundEvent.equals(event));
            }

            eventRepository.deleteEvent(event);
        }
        catch (SQLException e){
            fail();
        }
    }

    @ParameterizedTest
    @CsvSource({
            "true",
            "false"
    })
    public void deleteTest(String eventExists){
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
                eventRepository.deleteEvent(null);
                fail();
            } catch (SQLException e) {
                return;
            }
        }
        else{
            try {
                Event event = eventRepository.createEvent(testEvent).get();
                eventRepository.deleteEvent(event);
                Collection<Event> events = eventRepository.findAll();

                assertFalse(events.contains(event));
            } catch (SQLException e) {
                fail();
                throw new RuntimeException(e);
            }
        }
    }

    @ParameterizedTest
    @CsvSource({
            "true",
            "false"
    })
    public void createTest(String eventExists){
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

        if(exists){
            try {
                Event event = eventRepository.createEvent(testEvent).get();

                assertTrue(eventRepository.findAll().contains(event));

                eventRepository.deleteEvent(event);
            }
            catch (SQLException e) {
                fail();
            }
        }
        else{
            try {
                eventRepository.createEvent(null);
                fail();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @ParameterizedTest
    @CsvSource({
            "1,1",
            "1,2"
    })
    public void findByOrganizerIdTest(String inputId, String actualId) throws SQLException{
        Event testEvent = new Event(1,
                "John Testing",
                Long.parseLong(inputId),
                "Test Event",
                "Description",
                "Location",
                Time.valueOf(LocalTime.now()),
                Date.valueOf(LocalDate.now()),
                Date.valueOf(LocalDate.now()));

        try{
            Event event = eventRepository.createEvent(testEvent).get();
            Collection<Event> foundEvents = eventRepository.findByOrganizerId(Long.parseLong(actualId));

            if(inputId.equals(actualId)){
                assertTrue(foundEvents.contains(event));
            }
            else{
                assertFalse(foundEvents.contains(event));
            }

            eventRepository.deleteEvent(event);
        }
        catch (SQLException e){
            fail();
        }
    }

    @ParameterizedTest
    @CsvSource({
            "John Testing,1,Test Event,Description,Location,0,1",
            "John Coding,1,Test Event,Description,Location,0,1",
            "John Testing,2,Test Event,Description,Location,0,1",
            "John Testing,1,New Test Event,Description,Location,0,1",
            "John Testing,1,Test Event,New Description,Location,0,1",
            "John Testing,1,Test Event,Description, New Location,0,1",
            "John Testing,1,Test Event,Description,Location,1,1",
            "John Testing,1,Test Event,Description,Location,0,2",
            ",1,Test Event,Description,Location,0,1",
            "John Testing,,Test Event,Description,Location,0,1",
            "John Testing,1,,Description,Location,0,1",
            "John Testing,1,Test Event,,Location,0,1",
            "John Testing,1,Test Event,Description,,0,1",
            "John Testing,1,Test Event,Description,Location,-10,1",
            "John Testing,1,Test Event,Description,Location,0,-1"
    })
    public void updateTest(String newName,
                           String newId,
                           String newEventName,
                           String newDescription,
                           String newLocation,
                           String newHour,
                           String newMonth){
        Time originalTime = new Time(0,0,0);
        Date originalDate = new Date(2025,1,1);
        Event testEvent = new Event(1,
                "John Testing",
                1,
                "Test Event",
                "Description",
                "Location",
                originalTime,
                originalDate,
                originalDate);

        try {
            Event event = eventRepository.createEvent(testEvent).get();
            try {
                Event newEvent = new Event(event.id(),
                        newName,
                        Long.parseLong(newId),
                        newEventName,
                        newDescription,
                        newLocation,
                        new Time(Integer.parseInt(newHour),0,0),
                        new Date(2025,Integer.parseInt(newMonth),1),
                        originalDate);

                Event returnedNewEvent = eventRepository.updateEvent(newEvent).get();

                assertEquals(newEvent, returnedNewEvent);

                eventRepository.deleteEvent(returnedNewEvent);
            }
            catch (NumberFormatException e){
                eventRepository.deleteEvent(event);
                return;
            }
            catch (SQLException e) {
                eventRepository.deleteEvent(event);
                fail();
                throw new RuntimeException(e);
            }
        }
        catch (SQLException e){
            fail();
        }
    }
}
