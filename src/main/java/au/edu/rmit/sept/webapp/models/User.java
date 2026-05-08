package au.edu.rmit.sept.webapp.models;

public record User (long id, String username, String password, String email, String role) {
    public long id () { return this.id; }
    public String username () { return this.username; }
    public String password () { return this.password; }
}
