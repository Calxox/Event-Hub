package au.edu.rmit.sept.webapp;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
public class HomeControllerTests {
    @Autowired
    private MockMvc mockMvc;

    //Test that each url in HomeController returns it's correct page
    @ParameterizedTest
    @CsvSource({
            "/, home",
            "/home, home",
            "/about, about/about"
    })
    public void getPage(String URL, String expectedResult) throws Exception {
        try{
            mockMvc.perform(MockMvcRequestBuilders.get(URL))
                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andExpect(MockMvcResultMatchers.view().name(expectedResult));
        }
        catch(Exception e){
            fail();
        }
    }
}
