package au.edu.rmit.sept.webapp.controllers;


import au.edu.rmit.sept.webapp.models.Feedback;
import au.edu.rmit.sept.webapp.models.Event;
import au.edu.rmit.sept.webapp.models.RSVPs;
import au.edu.rmit.sept.webapp.models.Tags;
import au.edu.rmit.sept.webapp.security.CustomUserDetails;

import au.edu.rmit.sept.webapp.services.ImageService;

import au.edu.rmit.sept.webapp.services.EmailService;

import au.edu.rmit.sept.webapp.services.EventService;
import au.edu.rmit.sept.webapp.services.RSVPService;
import au.edu.rmit.sept.webapp.services.TagsService;
import au.edu.rmit.sept.webapp.services.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.*;
import java.sql.Time;
import java.sql.Date;
import java.sql.SQLException;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/events")
public class EventController {

    // 🔁 Toggle this later to use real backend
    private static final boolean STUB_MODE = false;

    private final FeedbackService feedbackService;

    private final EventService eventService;
    private final RSVPService rsvpService;
    private final TagsService tagsService;
    private final ImageService imageService;
    private final EmailService emailService;

    // In-memory store for stub mode
    private final Map<Long, Event> stubEvents = new LinkedHashMap<>();
    private long stubSeq = 1000L;

    @Autowired
    public EventController(EventService eventService, RSVPService rsvpService,TagsService tagsService, FeedbackService feedbackService, ImageService imageService, EmailService emailService) {
        this.eventService = eventService;
        this.rsvpService = rsvpService;
        this.tagsService = tagsService;
        this.feedbackService = feedbackService;
        this.imageService = imageService;
        this.emailService = emailService;
        if (STUB_MODE) initStubData();
    }

    private void initStubData() {
        if (!stubEvents.isEmpty()) return;
        stubEvents.put(1L, new Event(
                1L, "EventHub Team", 1001L,
                "Welcome Week BBQ", "Free food and meet your cohort!","Location",
                    Time.valueOf("12:30:00"),
                Date.valueOf(LocalDate.of(2025, Month.OCTOBER, 15)),
                new Date(System.currentTimeMillis())
        ));
        stubEvents.put(2L, new Event(
                2L, "RMIT Music", 1002L,
                "Open Mic Night", "Bring your instrument or voice.",
                "Location",
                Time.valueOf("12:30:00"),
                Date.valueOf(LocalDate.of(2025, Month.OCTOBER, 20)),
                new Date(System.currentTimeMillis())
        ));
        stubEvents.put(3L, new Event(
                3L, "AI Society", 1003L,
                "Hack Night", "Mini hackathon. Snacks provided.",
                "Location",
                Time.valueOf("12:30:00"),
                Date.valueOf(LocalDate.of(2025, Month.OCTOBER, 25)),
                new Date(System.currentTimeMillis())
        ));
        stubSeq = 4L;
    }

    /* =========================
       LIST + optional query params
       ========================= */
    @GetMapping("")
   public String events(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "organizer", required = false) String organizer,
            @RequestParam(value = "start", required = false) String start,
            @RequestParam(value = "end", required = false) String end,
            Model model
    ) throws SQLException {

        Collection<Event> all = STUB_MODE
                ? stubEvents.values()
                : eventService.findAll();

        DateTimeFormatter iso = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH);
        LocalDate startDate = parseDate(start, iso);
        LocalDate endDate   = parseDate(end, iso);

        String qNorm = norm(q);
        String orgNorm = norm(organizer);

        List<Event> filtered = all.stream().filter(ev -> {
            String name = norm(ev.eventName());
            String desc = norm(ev.eventDescription());
            String org  = norm(ev.organizer());

            boolean textOk = qNorm.isEmpty()
                    || name.contains(qNorm)
                    || desc.contains(qNorm)
                    || org.contains(qNorm);

            boolean orgOk = orgNorm.isEmpty() || org.contains(orgNorm);

            LocalDate evDate = (ev.dateStarting() == null) ? null : ev.dateStarting().toLocalDate();
            boolean startOk = (startDate == null) || (evDate != null && !evDate.isBefore(startDate));
            boolean endOk   = (endDate == null)   || (evDate != null && !evDate.isAfter(endDate));

            return textOk && orgOk && startOk && endOk;
        }).collect(Collectors.toList());

        model.addAttribute("events", filtered);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("organizer", organizer == null ? "" : organizer);
        model.addAttribute("start", start);
        model.addAttribute("end", end);
        model.addAttribute("allTags", tagsService.getAllTags());
        
        return "events/list";
    }

    /* =========================
       DETAILS + RSVP
       ========================= */
    @GetMapping("/eventdetails={id}")
    public String event(Model model, @PathVariable("id") long id) throws SQLException {
        Optional<Event> eventDetails = STUB_MODE
                ? Optional.ofNullable(stubEvents.get(id))
                : eventService.findById(id);

        if (eventDetails.isEmpty()) return "redirect:/events";

        Event event = eventDetails.get();
        model.addAttribute("event", event);

        List<Tags> eventTags = tagsService.getTagsForEvent(id);
        model.addAttribute("tags", eventTags);

        Collection<Feedback> feedbacks = feedbackService.listByEvent(id);
        model.addAttribute("feedbacks", feedbacks);

        // Get current user ID (if logged in)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean hasRSVPed = false;

        if (!STUB_MODE) {
            if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof CustomUserDetails userDetails) {
                long userId = userDetails.user().id();
                hasRSVPed = rsvpService.existRSVP(id, userId);
            }
        }

        String shareUrl = ServletUriComponentsBuilder.fromCurrentRequestUri().build().toUriString();
        model.addAttribute("shareUrl", shareUrl);
        model.addAttribute("hasRSVPed", hasRSVPed);

        if (STUB_MODE) {
            model.addAttribute("success", "Demo mode: this page is showing hardcoded data.");
        }

        return "events/details";
    }

    @PostMapping("/eventdetails={id}")
    public String toggleRSVP(@PathVariable("id") long id, RedirectAttributes redirectAttributes) throws SQLException {
        if (STUB_MODE) {
            redirectAttributes.addFlashAttribute("error", "Demo mode: RSVP is disabled (no backend yet).");
            return "redirect:/events/eventdetails=" + id;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails userDetails)) {
            redirectAttributes.addFlashAttribute("error", "You must be logged in to RSVP");
            return "redirect:/events/eventdetails=" + id;
        }

        long userId = userDetails.user().id();

        if (rsvpService.existRSVP(id, userId)) {
            rsvpService.delete(new RSVPs(0, id, userId));
            redirectAttributes.addFlashAttribute("success", "You have successfully un-RSVPed");
        } else {
            RSVPs rsvp = new RSVPs(0, id, userId);
            emailService.onRSVP(rsvp);
            rsvpService.save(rsvp);
            redirectAttributes.addFlashAttribute("success", "Successfully RSVPed! See you there");
        }

        return "redirect:/events/eventdetails=" + id;
    }

    /* =========================
       CREATE NEW EVENT
       ========================= */
    @GetMapping("/new")
    public String newEventForm(Model model) {
        model.addAttribute("allTags", tagsService.getAllTags());
        model.addAttribute("tagString", "");
        return "events/new";
    }

    @PostMapping("/new")
    public String createEvent(@RequestParam String eventName,
                              @RequestParam String eventDescription,
                              @RequestParam String eventLocation,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime timeStarting,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateStarting,
                              @RequestParam(required = false) String tags,
                              RedirectAttributes redirectAttributes,
                              Authentication authentication) {
        if (STUB_MODE) {
            long newId = stubSeq++;
            String organizer = "Demo User";
            long organizerId = 9999L;

            if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails cud) {
                organizer = cud.user().username();
                organizerId = cud.user().id();
            }

            Event stub = new Event(
                    newId, organizer, organizerId,
                    eventName, eventDescription,
                    "Location",
                    Time.valueOf(timeStarting),
                    Date.valueOf(dateStarting),
                    new Date(System.currentTimeMillis())
            );
            stubEvents.put(newId, stub);

            redirectAttributes.addFlashAttribute("success", "Demo mode: event created in memory.");
            return "redirect:/events";
        }

        try {
            String organizer = null;
            long organizerId = 0L;

            if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails cud) {
                organizer = cud.user().username();
                organizerId = cud.user().id();
            }
            
            LocalDateTime dateTime = LocalDateTime.of(dateStarting, timeStarting);

            if (dateTime.isBefore(LocalDateTime.now())){
              throw new Exception("Date is in the past");

            }

            Event newEvent = new Event(
                    0L,                               // id (let DB assign)
                    organizer,                        // organizer (optional)
                    organizerId,                      // organizerId (optional)
                    eventName,
                    eventDescription,
                    eventLocation,
                    Time.valueOf(timeStarting),
                    Date.valueOf(dateStarting),       // convert LocalDate -> java.sql.Date
                    new Date(System.currentTimeMillis()) // dateCreated = now
            );
            Optional<Event> savedEventOpt = eventService.create(newEvent);
            if (savedEventOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Failed to create event.");
                return "redirect:/events/new";
            }

            emailService.onNewEvent(savedEventOpt.get());

            Event savedEvent = savedEventOpt.get();

            if (tags != null && !tags.trim().isEmpty()) {
                List<String> tagList = Arrays.stream(tags.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(String::toLowerCase)
                        .distinct()
                        .collect(Collectors.toList());

                for (String tagName : tagList) {
                    tagsService.addTag(savedEvent.id(), tagName);
                }
            }

            redirectAttributes.addFlashAttribute("success", "Event created successfully!");
            return "redirect:/events";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create event: " + e.getMessage());
            return "redirect:/events/new";
        }
    }

    @GetMapping("/edit={id}")
    public String editEventForm(@PathVariable("id") long id, Model model,Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            Optional<Event> eventDetails = eventService.findById(id);
            if (eventDetails.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Event not found.");
                return "redirect:/events";
            }
            Event event = eventDetails.get();
            if (!(authentication != null && authentication.getPrincipal() instanceof CustomUserDetails cud) ||
                    event.organizerId() != cud.user().id()) {
                redirectAttributes.addFlashAttribute("error", "You are not authorized to edit this event.");
                return "redirect:/events/eventdetails=" + id;
            }
            model.addAttribute("event", event);

            // event-specific tags (to render as chips)
            List<Tags> eventTags = tagsService.getTagsForEvent(id);
            model.addAttribute("tags", eventTags);

            // CSV for hidden field (used by JS)
            String tagString = eventTags.stream()
                    .map(Tags::tagName)
                    .collect(Collectors.joining(","));
            model.addAttribute("tagString", tagString);

            // global tag names for suggestion list
            model.addAttribute("allTags", tagsService.getAllTags());

            return "events/edit"; // points to events/edit.html (your form)
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error loading event: " + e.getMessage());
            return "redirect:/events";
        }
    }

    @PostMapping("/edit={id}")
    public String updateEvent(@PathVariable("id") long id,
                              @RequestParam String eventName,
                              @RequestParam String eventDescription,
                              @RequestParam String eventLocation,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime timeStarting, 
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateStarting,
                              @RequestParam(required = false) String tags,
                              RedirectAttributes redirectAttributes,
                              Authentication authentication) {
        try {
            Optional<Event> existingEventOpt = eventService.findById(id);
            if (existingEventOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Event not found.");
                return "redirect:/events";
            }

            Event existingEvent = existingEventOpt.get();

            // keep organizer fields the same (or enforce authentication if needed)
            String organizer = existingEvent.organizer();
            long organizerId = existingEvent.organizerId();

            if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails cud) {
                organizer = cud.user().username();
                organizerId = cud.user().id();
            }
            LocalDateTime dateTime = LocalDateTime.of(dateStarting, timeStarting);

            if (dateTime.isBefore(LocalDateTime.now())){
              throw new Exception("Date is in the past");

            }
            
            Event updatedEvent = new Event(
                    id,                          // same id
                    organizer,                   // organizer (from existing or user)
                    organizerId,                 // organizerId
                    eventName,                   // updated name
                    eventDescription,            // updated description
                    eventLocation,
                    Time.valueOf(timeStarting),
                    Date.valueOf(dateStarting),  // updated start date
                    existingEvent.dateCreated()  // keep original dateCreated
            );

            eventService.update(updatedEvent);

            tagsService.deleteTagsForEvent(id);
            if (tags != null && !tags.trim().isEmpty()) {
                List<String> tagList = Arrays.stream(tags.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(String::toLowerCase)
                        .distinct()
                        .collect(Collectors.toList());

                for (String tagName : tagList) {
                    tagsService.addTag(id, tagName);
                }
            }

            redirectAttributes.addFlashAttribute("success", "Event updated successfully!");
            return "redirect:/events/eventdetails=" + id;

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update event: " + e.getMessage());
            return "redirect:/events/edit=" + id;
        }
    }
    @GetMapping("/manage")
    public String manageMyEvents(Model model, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            if (!(authentication != null && authentication.getPrincipal() instanceof CustomUserDetails cud)) {
                redirectAttributes.addFlashAttribute("error", "You must be logged in as an organizer.");
                return "redirect:/dashboard";
            }
            
            // fetch all Events if admin or hadmin
            String role = cud.user().role();
            if (role.equals("hadmin") || role.equals("admin")){
              Collection<Event> allEvents = eventService.findAll();
              model.addAttribute("events", allEvents);
              model.addAttribute("username", cud.user().username());
              return "events/manage";
            }
            // Fetch only events created by this organizer
            long organizerId = cud.user().id();
            Collection<Event> myEvents = eventService.findByOrganizerId(organizerId);
            model.addAttribute("events", myEvents);
            model.addAttribute("username", cud.user().username());
            return "events/manage"; // points to manage.html
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Could not load your events: " + e.getMessage());
            return "redirect:/dashboard";
        }
    }
    @PostMapping("/delete={id}")
    public String removeEvent(@PathVariable("id") long id,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            Optional<Event> eventOpt = eventService.findById(id);
            if (eventOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Event not found.");
                return "redirect:/events/manage";
            }

            Event event = eventOpt.get();

            boolean isAdmin = false;
            long currentUserId = -1L;

            if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails cud) {
                currentUserId = cud.user().id();
                String role = String.valueOf(cud.user().role()).toLowerCase();
                isAdmin = role.equals("admin") || role.equals("hadmin");
            }

            boolean isOwner = (event.organizerId() == currentUserId);

            // block if NOT admin and NOT owner
            if (!(isAdmin || isOwner)) {
                redirectAttributes.addFlashAttribute("error", "You are not authorized to delete this event.");
                return "redirect:/events/manage";
            }


            eventService.delete(event);
            imageService.deleteImagesByEvent(id);
            emailService.onDeleteEvent(event);
            redirectAttributes.addFlashAttribute("success", "Event deleted successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error deleting event: " + e.getMessage());
        }

        return "redirect:/events/manage";
    }
    // ADD this new handler below your RSVP POST handler

@PostMapping("/eventdetails={id}/feedback")
public String createFeedback(@PathVariable("id") long eventId,
                             @RequestParam(required = false) String name,
                             @RequestParam("message") String message,
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
    try {
        long userId = 0L;
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails cud) {
            userId = cud.user().id();
            // If name field was left blank, default to logged-in username
            if (name == null || name.isBlank()) {
                name = cud.user().username();
            }
        }

        if (message == null || message.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please enter feedback.");
            return "redirect:/events/eventdetails=" + eventId;
        }

        feedbackService.create(eventId, userId, name, message.trim());
        redirectAttributes.addFlashAttribute("success", "Thanks for your feedback!");
        return "redirect:/events/eventdetails=" + eventId;

    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error", "Failed to submit feedback: " + e.getMessage());
        return "redirect:/events/eventdetails=" + eventId;
    }
}

@PostMapping("/{eventId}/feedback/{id}/delete")
public String deleteFeedbackFromEvent(@PathVariable long eventId,
                                      @PathVariable long id,
                                      Authentication auth,
                                      RedirectAttributes ra) throws SQLException {
    Optional<Feedback> fbOpt = feedbackService.get(id);
    if (fbOpt.isEmpty()) {
        ra.addFlashAttribute("error", "Feedback not found.");
        return "redirect:/events/eventdetails=" + eventId;
    }

    Feedback fb = fbOpt.get();
    if (fb.eventId() != eventId) {
        // Safety guard: URL eventId must match feedback’s eventId
        ra.addFlashAttribute("error", "Feedback does not belong to this event.");
        return "redirect:/events/eventdetails=" + eventId;
    }

    long currentUserId = -1L;
    boolean isAdmin = false;

    if (auth != null && auth.getPrincipal() instanceof CustomUserDetails cud) {
        currentUserId = cud.user().id();
        isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    boolean isOwner = (currentUserId == fb.userId());

    boolean deleted = feedbackService.delete(id);
    ra.addFlashAttribute(deleted ? "success" : "error",
            deleted ? "Feedback deleted." : "Failed to delete feedback.");

    return "redirect:/events/eventdetails=" + eventId;
}


    /* =========================
       Helpers
       ========================= */
    private static String norm(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ENGLISH);
    }
    private static LocalDate parseDate(String raw, DateTimeFormatter fmt) {
        if (raw == null || raw.isBlank()) return null;
        try { return LocalDate.parse(raw, fmt); }
        catch (DateTimeParseException e) { return null; }
    }
}
