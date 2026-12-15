package kaku.mayerdua.models;

public class Guest implements RecordConvertible {
    private String id, eventId, name, email, invitation, rsvp;
    private boolean attended;

    public Guest(String id, String eventId, String name, String email, String invitation, String rsvp, boolean attended) {
        this.id = id;
        this.eventId = eventId;
        this.name = name;
        this.email = email;
        this.invitation = invitation;
        this.rsvp = rsvp;
        this.attended = attended;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEventId() {
        return eventId;
    }

    public String getEmail() {
        return email;
    }

    public String toRecord() {
        return String.join("|", id, eventId, name, email, invitation, rsvp, "" + attended);
    }

    public String toString() {
        return name + " | " + email + " | RSVP: " + rsvp + " | Attended: " + attended;
    }
}
