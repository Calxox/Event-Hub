package au.edu.rmit.sept.webapp;

import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.repositories.EventRepository;
import au.edu.rmit.sept.webapp.repositories.EventRepositoryImpl;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import javax.sql.DataSource;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class EventControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private DataSource dataSource;

    @BeforeAll
    public void setup(){
        eventRepository = new EventRepositoryImpl(dataSource);
    }

    @ParameterizedTest
    @CsvSource({
            "'',orangizer,01-01-2025,01-12-2025",
            "test,orangizer,01-01-2025,01-12-2025",
            "'','',01-01-2025,01-12-2025",
            "'',orangizer,,01-12-2025",
            "'',orangizer,01-01-2025,",
            "'','',,",
    })
    @WithMockUser(username="John", roles="user")
    public void getEventPageTest(String q, String organizer, String start, String end){
        try {
            mockMvc.perform(get("/events")
                    .with(csrf())
                    .param("q", q)
                    .param("organizer", organizer)
                    .param("start", start)
                    .param("end", end)
            ).andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(model().attribute("q",q))
            .andExpect(model().attribute("organizer",organizer))
            .andExpect(model().attribute("start",start))
            .andExpect(model().attribute("end",end))
            .andExpect(model().attributeExists("allTags"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    @Test
    @WithMockUser(username="John", roles="organizer")
    public void newFormTest(){
        try {
            mockMvc.perform(get("/events/new")
                    .with(csrf()))
                    .andExpect(MockMvcResultMatchers.view().name("events/new"))
                    .andExpect(MockMvcResultMatchers.status().isOk());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
