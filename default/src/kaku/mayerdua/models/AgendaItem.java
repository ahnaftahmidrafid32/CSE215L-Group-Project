package kaku.mayerdua.models;

/** One scheduled session within a corporate event. Times use HH:mm (24-hour) format. */
public class AgendaItem implements RecordConvertible {
    private final String id;
    private final String eventId;
    private String title;
    private String description;
    private String speakerName;
    private String startTime;
    private String endTime;
    private String sessionLocation;

    public AgendaItem(String id, String eventId, String title, String description,
                      String speakerName, String startTime, String endTime,
                      String sessionLocation) {
        this.id = requireText(id, "Agenda ID");
        this.eventId = requireText(eventId, "Event ID");
        updateDetails(title, description, speakerName, startTime, endTime, sessionLocation);
    }

    public String getId() { return id; }
    public String getEventId() { return eventId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getSpeakerName() { return speakerName; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getSessionLocation() { return sessionLocation; }

    public void updateDetails(String title, String description, String speakerName,
                              String startTime, String endTime, String sessionLocation) {
        this.title = requireText(title, "Agenda title");
        this.description = description == null ? "" : description.trim();
        this.speakerName = speakerName == null ? "" : speakerName.trim();
        this.startTime = requireText(startTime, "Start time");
        this.endTime = requireText(endTime, "End time");
        this.sessionLocation = sessionLocation == null ? "" : sessionLocation.trim();
        validateTimeRange();
    }

    public void validateTimeRange() {
        try {
            java.time.LocalTime start = java.time.LocalTime.parse(startTime);
            java.time.LocalTime end = java.time.LocalTime.parse(endTime);
            if (!end.isAfter(start)) {
                throw new IllegalArgumentException("Agenda end time must be after start time.");
            }
        } catch (java.time.format.DateTimeParseException ex) {
            throw new IllegalArgumentException("Agenda times must use HH:mm format.", ex);
        }
    }

    public boolean overlaps(AgendaItem other) {
        if (other == null) return false;
        java.time.LocalTime aStart = java.time.LocalTime.parse(startTime);
        java.time.LocalTime aEnd = java.time.LocalTime.parse(endTime);
        java.time.LocalTime bStart = java.time.LocalTime.parse(other.startTime);
        java.time.LocalTime bEnd = java.time.LocalTime.parse(other.endTime);
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }

    @Override
    public String toRecord() {
        return String.join("|", encode(id), encode(eventId), encode(title),
                encode(description), encode(speakerName), encode(startTime),
                encode(endTime), encode(sessionLocation));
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
