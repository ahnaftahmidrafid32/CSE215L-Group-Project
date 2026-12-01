package kaku.mayerdua.models;

import kaku.mayerdua.enums.RSVPStatus;

/** Registration and attendance details for a corporate-event participant. */
public class CorporateParticipant implements RecordConvertible {
    private final String participantId;
    private final String eventId;
    private String name;
    private String email;
    private String phone;
    private RSVPStatus registrationStatus;
    private boolean attended;

    public CorporateParticipant(String participantId, String eventId,
                                String name, String email, String phone) {
        this(participantId, eventId, name, email, phone, RSVPStatus.PENDING, false);
    }

    public CorporateParticipant(String participantId, String eventId,
                                String name, String email, String phone,
                                RSVPStatus registrationStatus, boolean attended) {
        this.participantId = requireText(participantId, "Participant ID");
        this.eventId = requireText(eventId, "Event ID");
        this.name = requireText(name, "Participant name");
        this.email = requireText(email, "Email");
        this.phone = phone == null ? "" : phone.trim();
        this.registrationStatus = registrationStatus == null
                ? RSVPStatus.PENDING : registrationStatus;
        this.attended = attended;
    }

    public String getParticipantId() { return participantId; }
    public String getEventId() { return eventId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public RSVPStatus getRegistrationStatus() { return registrationStatus; }
    public boolean hasAttended() { return attended; }

    public void setName(String name) { this.name = requireText(name, "Participant name"); }
    public void setEmail(String email) { this.email = requireText(email, "Email"); }
    public void setPhone(String phone) { this.phone = phone == null ? "" : phone.trim(); }
    public void setRegistrationStatus(RSVPStatus status) {
        if (status == null) throw new IllegalArgumentException("Registration status is required.");
        this.registrationStatus = status;
    }
    public void markAttendance(boolean attended) { this.attended = attended; }

    @Override
    public String toRecord() {
        return String.join("|", encode(participantId), encode(eventId), encode(name),
                encode(email), encode(phone), registrationStatus.name(),
                Boolean.toString(attended));
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        return value.trim();
    }

    private static String encode(String value) {
        return java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
