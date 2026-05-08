package au.edu.rmit.sept.webapp.models;

import java.sql.Date;

public record Email (int id, String to,String subject,String body,String status, Date scheduledTime){
    public int id(){return id;}
    public String to(){ return this.to;}
    public String subject(){ return this.subject;}
    public String  body(){ return this.body;}
    public Date scheduledTime(){ return this.scheduledTime;}
}

