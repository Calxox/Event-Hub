package au.edu.rmit.sept.webapp.models;

import java.sql.Time;
import java.sql.Date;


public record Event(long id, 
                  String organizer, 
                  long organizerId, 
                  String eventName, 
                  String eventDescription, 
                  String eventLocation,
                  Time timeStarting, 
                  Date dateStarting, 
                  Date dateCreated) {

    public Date date(){
       return dateStarting;
    }

    public long getId() { return id; }
    public String getOrganizer() { return organizer; }
    public long getOrganizerId() { return organizerId; }
    public String getEventName() { return eventName; }
    public String getEventDescription() { return eventDescription; }
    public Date getDateStarting() { return dateStarting; }
    public Date getDateCreated() { return dateCreated; }
}
