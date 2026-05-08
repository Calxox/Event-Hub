package au.edu.rmit.sept.webapp;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.repositories.EventRepository;
import au.edu.rmit.sept.webapp.repositories.EventRepositoryImpl;
import au.edu.rmit.sept.webapp.repositories.TagsRepository;
import au.edu.rmit.sept.webapp.repositories.TagsRepositoryImpl;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import au.edu.rmit.sept.webapp.models.Tags;

import javax.sql.DataSource;

import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)

public class TagsRepositoryTests {

    @Autowired
    private TagsRepository tagsRepository;
    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    private Event event;

    @BeforeAll
    public void setup() {
        tagsRepository = new TagsRepositoryImpl(jdbcTemplate);
        eventRepository = new EventRepositoryImpl(dataSource);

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

            Optional<Event> outputEvent = eventRepository.createEvent(testEvent);
            event = outputEvent.get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @AfterAll
    public void cleanup() {
        try {
            tagsRepository.deleteByEventId(event.getId());
            eventRepository.deleteEvent(event);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest
    @CsvSource({
        "1,Test event, true",
        "1,Test event, false",
        "-1,Test event, true",
        "1,,true",
        "1,,false"
    })
    public void saveTest(String tagId, String tagName, String hasEvent){
        boolean doesHaveEvent = (hasEvent.equals("true"));
        if(doesHaveEvent){
            Tags tag = new Tags(Long.parseLong(tagId), event.id(), tagName);
            Tags outputTag = tagsRepository.save(tag);

            assertEquals(event.id(), outputTag.eventId());
            assertEquals(tagName.trim().toLowerCase(), outputTag.tagName());

            tagsRepository.deleteByEventId(event.id());
        }
        else{
            try{
                //If the tag gets added then fail
                Tags tag = new Tags(Long.parseLong(tagId), -1, tagName);
                Tags outputTag = tagsRepository.save(tag);

                tagsRepository.deleteByEventId(outputTag.eventId());
                fail();
            }
            catch (NullPointerException e){
                fail();
                return;
            }
            catch(Exception e){
                return;
            }
        }
    }

    @ParameterizedTest
    @CsvSource({
            "true",
            "false"
    })
    public void findByEventIdTest(String hasTag){
        boolean eventHasTag = (hasTag.equals("true"));

        if(eventHasTag){
            Tags tag = new Tags(1, event.id(), "Test tag");
            tag = tagsRepository.save(tag);

            List<Tags> tags = tagsRepository.findByEventId(event.id());
            tagsRepository.deleteByEventId(event.id());

            assertTrue(tags.contains(tag));
        }
        else{
            List<Tags> tags = tagsRepository.findByEventId(event.id());
            assertTrue(tags.size() == 0);
        }
    }

    //A tag needs an event so an invalid event with a tag would cause saving to fail
    @ParameterizedTest
    @CsvSource({
        "true,true",
        "true,false",
        "false,false"
    })
    public void deleteByEventIdTest(String hasEvent, String hasTag){
        if(hasTag.equals("true")){
            Tags tag = new Tags(1, event.id(), "Test event");
            tagsRepository.save(tag);
        }

        if(hasEvent.equals("true")) {
            try {
                tagsRepository.deleteByEventId(event.id());
            } catch (Exception e) {
                fail();
            }
        }
        else {
            try {
                tagsRepository.deleteByEventId(-1);
                fail();
            } catch (Exception e) {
                return;
            }
        }
    }

    @Test
    public void findAllTagNamesTest(){
        Tags tag = new Tags(1, event.id(), "Test event");
        tagsRepository.save(tag);

        List<String> names = tagsRepository.findAllTagNames();

        assertTrue(names.contains("Test event".trim().toLowerCase()));
        tagsRepository.deleteByEventId(event.id());
    }
}
