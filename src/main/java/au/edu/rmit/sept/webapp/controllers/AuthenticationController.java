package au.edu.rmit.sept.webapp.controllers;

import au.edu.rmit.sept.webapp.models.User;
import au.edu.rmit.sept.webapp.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


import java.util.Optional;
import java.util.regex.Pattern;

@Controller
public class AuthenticationController {

    private final UserService service;

    @Autowired
    public AuthenticationController(UserService service) {
        this.service = service;
    }

    private boolean passwordChecker(String password) {
        String PASSWORD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#^()\\-_=+{};:,<.>]).{8,}$";
        Pattern pattern = Pattern.compile(PASSWORD_PATTERN);
        return pattern.matcher(password).matches();
    }

    @GetMapping("/login")
    public String  login() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if(auth != null && auth.isAuthenticated()&& !"anonymousUser".equals(auth.getPrincipal())){
            return "redirect:/home";
        }
        return "auth-pages/login";
    }



    @GetMapping("/banned")
    public String logout() {
        return "auth-pages/banned";
    }

    // Mapping to /signup, going to Eventhub/signup maps to signup.html if logged in map to home
    @GetMapping("/signup")
    public String signup() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if(auth != null && auth.isAuthenticated()&& !"anonymousUser".equals(auth.getPrincipal())){
            return "redirect:/home";
        }

        return "auth-pages/signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String username,
                         @RequestParam String password,
                         @RequestParam String confirmPassword,
                         @RequestParam String email,
                         Model model) { // one signup is clicked

        if(username.length() < 3){
            model.addAttribute("error", "Username must be above 3 characters");
            return "auth-pages/signup";
        }
        if(!passwordChecker(password)){
            model.addAttribute("passwordError", "Password needs to be at least 8 characters, Uppercase and Lowercase, numbers and special characters");
            return "auth-pages/signup";
        }
        if(!password.equals(confirmPassword)){
            model.addAttribute("passwordError", "Passwords do not match!");
            return "auth-pages/signup";
        }
        if(service.getEmail(email) != null){
            model.addAttribute("emailError", "Email already exists!");
            return "auth-pages/signup";
        }
        if(service.getUserByName(username).isPresent()){
            model.addAttribute("usernameError", "Username already exists!");
            return "auth-pages/signup";
        }

        Optional<User> created = service.createUser(new User(1, username, password, email, "user"));

        if(created.isPresent()) {
            return "redirect:/login";
        }else{
            model.addAttribute("error", "Error creating user!");
            return "auth-pages/signup";
        }
    }

}
