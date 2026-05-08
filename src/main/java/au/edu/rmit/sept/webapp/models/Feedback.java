package au.edu.rmit.sept.webapp.models;

import java.time.LocalDateTime;


public record Feedback(long id, 
                  long eventId,
                  long userId,
                  String name,
                  String message,
                  LocalDateTime created_At) {

    }
