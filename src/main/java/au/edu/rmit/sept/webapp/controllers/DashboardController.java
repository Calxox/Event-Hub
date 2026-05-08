package au.edu.rmit.sept.webapp.controllers;

import au.edu.rmit.sept.webapp.models.*;
import au.edu.rmit.sept.webapp.security.CustomUserDetails;
import au.edu.rmit.sept.webapp.services.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;   
import java.util.Collection;
import java.util.stream.Collectors;
import java.util.ArrayList;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {
    private final EventService eventService;
    private final RSVPService rsvpService;
    private final UserService userService;
    private final TagsService tagsService;

    public DashboardController(EventService eventService, RSVPService rsvpService, UserService userService, TagsService tagsService) {
        this.eventService = eventService;
        this.rsvpService = rsvpService;
        this.userService = userService;
        this.tagsService = tagsService;
    }

    @GetMapping("")
    public String showDashboard(Model model) throws SQLException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return "redirect:/login";

        var rawAuthorities = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        var roles = rawAuthorities.stream()
                .map(a -> a.replaceFirst("(?i)^ROLE_", ""))
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        String username = auth.getName(); // same as CustomUserDetails#getUsername()

        model.addAttribute("authorities", rawAuthorities);
        model.addAttribute("roles", roles);
        model.addAttribute("username", username);

        if(auth.getPrincipal()  instanceof CustomUserDetails userDetails) {
            Collection<RSVPs> rsvps = rsvpService.findByUserId(userDetails.user().id());

            Collection<Event> events = new ArrayList<>();
            for(var rsvp : rsvps) {
                Optional<Event> event = eventService.findById(rsvp.eventId());
                event.ifPresent(events::add);
            }
            model.addAttribute("events", events);

            model.addAttribute("suggestions", suggestForUser(userDetails.user().id(), 5));
        }
        return "dashboard/dashboard";
    }

    @PreAuthorize("hasRole('admin')&& hasRole('hadmin')")
    @GetMapping("/manageUsers")
    public String manageUsers(Model model){
        Collection<User> users = userService.getAll();
        model.addAttribute("users", users);
        return "dashboard/manageUsers";
    }


    @PreAuthorize("hasRole('admin') && hasRole('hadmin')")
    @PostMapping("/manageUsers")
    public String changeRole(Model model, @RequestParam long id,
                             @RequestParam String role){
        userService.updateUser(id, role);
        model.addAttribute("success", true);

        return "redirect:/dashboard/manageUsers";
    }

    @PreAuthorize("hasAnyRole('admin', 'hadmin')")
    @GetMapping("/transfer-Head-Admin")
    public String transfer(Model model){
      model.addAttribute("users", userService.getAll());
      return "dashboard/transfer";
    }
    
    @PreAuthorize("hasAnyRole('admin', 'hadmin')")
    @PostMapping("/transfer-Head-Admin")
    public String transferAdmin(Model model, @RequestParam long id, Authentication authentication, HttpServletRequest request,
                         HttpServletResponse response){
      if(authentication != null && authentication.getPrincipal() instanceof CustomUserDetails cud){
        long Hadmin_id = cud.user().id();
        userService.updateUser(Hadmin_id, "user");
        userService.updateUser(id, "hadmin");
        new SecurityContextLogoutHandler().logout(request, response, authentication);
      }
      return "redirect:/dashboard/transfer-Head-Admin";
    }

    @GetMapping("/go")
    public String go(@RequestParam("action") String action) {
        return switch (action) {
            // user, will be implemented at a later point
            case "viewMyRsvps" -> "redirect:/me/rsvps";
            case "openMyCalendar" -> "redirect:/me/calendar";

            // organizer will be implemented at a later point
            case "createEvent" -> "redirect:/events/new";
            case "manageMyEvents" -> "redirect:/events/manage";

            // admin will be implemented at a later point
            case "adminManageUsers" -> "redirect:/dashboard/manageUsers";
            case "adminManageEvents" -> "redirect:/events/manage";

            // hadmin (head admin) will be implemented at a later point, you will be an admin
            case "hadminManageUsers" -> "redirect:/dashboard/manageUsers";
            case "hadminManageEvents" -> "redirect:/events/manage";
            case "hadminMakeAdmins" -> "redirect:/dashboard/transfer-Head-Admin";
            default -> "redirect:/dashboard";
        };
    }

  private List<Event> suggestForUser(long userId, int limit) throws SQLException {
        // 1) Build user tag profile from past RSVPs
        Collection<RSVPs> myRsvps = rsvpService.findByUserId(userId);
        Set<Long> rsvpedEventIds = myRsvps.stream().map(RSVPs::eventId).collect(Collectors.toSet());

        Map<String, Integer> tagWeights = new HashMap<>();
        for (var r : myRsvps) {
            for (Tags t : tagsService.getTagsForEvent(r.eventId())) {
                String tag = safeLower(t.tagName());
                if (!tag.isEmpty()) tagWeights.merge(tag, 1, Integer::sum);
            }
        }

        // If no history -> return upcoming events sorted by soonest
        Collection<Event> all = eventService.findAll();
        LocalDate today = LocalDate.now();

        // 2) Score candidates
        List<ScoredEvent> scored = new ArrayList<>();
        for (Event ev : all) {
            if (rsvpedEventIds.contains(ev.id())) continue;                   // skip already RSVP’d
            if (ev.dateStarting() == null) continue;
            LocalDate evDate = ev.dateStarting().toLocalDate();
            if (evDate.isBefore(today)) continue;                              // suggest upcoming only

            int score = 0;
            for (Tags t : tagsService.getTagsForEvent(ev.id())) {
                score += tagWeights.getOrDefault(safeLower(t.tagName()), 0);
            }

            // tiny bonus if organizer matches any previously RSVP’d organizer (simple heuristic)
            boolean likedOrganizer = all.stream()
                    .filter(e -> rsvpedEventIds.contains(e.id()))
                    .anyMatch(e -> Objects.equals(safeLower(e.organizer()), safeLower(ev.organizer())));
            if (likedOrganizer) score += 1;

            // If user has no profile yet, score stays 0; we’ll just sort by date
            scored.add(new ScoredEvent(ev, score, evDate));
        }

        // 3) Sort by: score desc, date asc, name asc
        scored.sort(Comparator
                .comparingInt(ScoredEvent::score).reversed()
                .thenComparing(ScoredEvent::date)
                .thenComparing(se -> Optional.ofNullable(se.event().eventName()).orElse("")));

        // 4) Take top N and return
        return scored.stream().limit(limit).map(ScoredEvent::event).toList();
    }
  private String safeLower(String s) { return s == null ? "" : s.trim().toLowerCase(Locale.ENGLISH); }

  private record ScoredEvent(Event event, int score, LocalDate date) {}
}
