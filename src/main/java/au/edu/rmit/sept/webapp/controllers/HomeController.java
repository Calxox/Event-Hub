package au.edu.rmit.sept.webapp.controllers;



import au.edu.rmit.sept.webapp.services.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.sql.SQLException;


// Eventhub = localhost:8080
// Controller class for routes of the application

@Controller
public class HomeController {
    public final EventService eventService;

    @Autowired
    public HomeController(EventService eventService) {
        this.eventService = eventService;
    }

    // Mapping to /, going to Eventhub/ || Eventhub goes to index.html
    @GetMapping("/")
    public String index(Model model) throws SQLException {
        model.addAttribute("events", eventService.findAll());
        return "home";
    }

    // Mapping to /home, going to Eventhub/home also goes to index.html
    @GetMapping("/home")
    public String home(){
        return "home";
    }


    @GetMapping("/about")
    public String about() {
        return "about/about";
    }
}